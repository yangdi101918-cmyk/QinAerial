package com.qinplus.qinaerial.byd

import android.content.Context
import com.qinplus.qinaerial.data.BydVehicleState

/**
 * 比亚迪 DiLink 3.0 只读原车数据反射桥接（2021 款秦 PLUS DM-i 55KM 旗舰型）：
 * 仅读取电量/续航、最近 50km 油耗/电耗、四轮胎压、车外温度、大灯状态与 12V 电压；
 * 严格不调用任何空调控制接口，完整保留原厂底部空调栏。
 */
object BydVehicleBridge {

    fun readState(context: Context): BydVehicleState {
        val appCtx = context.applicationContext
        val statDevice = getBydInstance("android.hardware.bydauto.statistic.BYDAutoStatisticDevice", appCtx)
        val tyreDevice = getBydInstance("android.hardware.bydauto.tyre.BYDAutoTyreDevice", appCtx)
        val instDevice = getBydInstance("android.hardware.bydauto.instrument.BYDAutoInstrumentDevice", appCtx)
        val lightDevice = getBydInstance("android.hardware.bydauto.light.BYDAutoLightDevice", appCtx)
        val bodyDevice = getBydInstance("android.hardware.bydauto.bodywork.BYDAutoBodyworkDevice", appCtx)
        val energyDevice = getBydInstance("android.hardware.bydauto.energy.BYDAutoEnergyDevice", appCtx)

        val anyConnected = listOf(statDevice, tyreDevice, instDevice, lightDevice, bodyDevice, energyDevice).any { it != null }

        val soc = callInt(statDevice, "getElecPercentageValue")?.takeIf { it in 0..100 }
            ?: callDouble(statDevice, "getElecPercentageValue")?.toInt()?.takeIf { it in 0..100 }
        val evRange = callInt(statDevice, "getElecDrivingRangeValue")?.takeIf { it in 0..2000 }
        val fuelRange = callInt(statDevice, "getFuelDrivingRangeValue")?.takeIf { it in 0..3000 }
        val totalKm = callInt(statDevice, "getTotalMileageValue")?.takeIf { it >= 0 }

        // 最近 50km 油耗与电耗（兼容不同 DiLink 3.0 固件方法名）
        val fuel50 = (callDouble(statDevice, "getLastFuelConPhmValue")
            ?: callDouble(statDevice, "getTotalFuelConPhmValue"))
            ?.takeIf { it > 0.0 && it < 50.0 }
        val elec50 = (callDouble(statDevice, "getLastElecConPhmValue")
            ?: callDouble(statDevice, "getTotalElecConPhmValue"))
            ?.takeIf { it > 0.0 && it < 80.0 }

        // 四轮胎压（1=左前, 2=右前, 3=左后, 4=右后；过滤无效哨兵值）
        val fl = readTyreKpa(tyreDevice, 1)
        val fr = readTyreKpa(tyreDevice, 2)
        val rl = readTyreKpa(tyreDevice, 3)
        val rr = readTyreKpa(tyreDevice, 4)

        val outTemp = (callInt(instDevice, "getOutCarTemperature")
            ?: callInt(instDevice, "getExternalTemperature"))
            ?.takeIf { it in -50..80 }

        val headLightRaw = callIntWithIntArg(lightDevice, "getLightStatus", 1)
            ?: callIntWithIntArg(lightDevice, "getLightStatus", 2)
        val headlightsOn = when (headLightRaw) {
            1 -> true
            0 -> false
            else -> null
        }

        val v12 = callDouble(bodyDevice, "getBatteryVoltageLevel")?.takeIf { it in 8.0..18.0 }

        // 读取 EV / HEV 能源模式（BYDAutoEnergyDevice.getEnergyMode）
        val rawEnergy = callInt(energyDevice, "getEnergyMode")
        val evConst = getStaticInt("android.hardware.bydauto.energy.BYDAutoEnergyDevice", "ENERGY_MODE_EV") ?: 1
        val hevConst = getStaticInt("android.hardware.bydauto.energy.BYDAutoEnergyDevice", "ENERGY_MODE_HEV") ?: 3
        val isHev = when (rawEnergy) {
            hevConst -> true
            evConst -> false
            else -> null
        }

        return BydVehicleState(
            isConnected = anyConnected,
            socPercent = soc,
            evRangeKm = evRange,
            fuelRangeKm = fuelRange,
            totalMileageKm = totalKm,
            outsideTempC = outTemp,
            headlightsOn = headlightsOn,
            tpmsFlKpa = fl,
            tpmsFrKpa = fr,
            tpmsRlKpa = rl,
            tpmsRrKpa = rr,
            fuel50LPer100 = fuel50,
            elec50KwhPer100 = elec50,
            battery12V = v12,
            isHevMode = isHev
        )
    }

    /**
     * 调用比亚迪原车接口切换 EV / HEV 模式（BYDAutoEnergyDevice.setEnergyMode）。
     * 若当前固件限制第三方写入权限，将安全捕获并返回 false，绝不崩溃。
     */
    fun setEnergyMode(context: Context, toHev: Boolean): Boolean {
        val energyDevice = getBydInstance(
            "android.hardware.bydauto.energy.BYDAutoEnergyDevice",
            context.applicationContext
        ) ?: return false
        val targetMode = if (toHev) {
            getStaticInt("android.hardware.bydauto.energy.BYDAutoEnergyDevice", "ENERGY_MODE_HEV") ?: 3
        } else {
            getStaticInt("android.hardware.bydauto.energy.BYDAutoEnergyDevice", "ENERGY_MODE_EV") ?: 1
        }
        return runCatching {
            val m = energyDevice.javaClass.getMethod("setEnergyMode", Int::class.javaPrimitiveType)
            val res = (m.invoke(energyDevice, targetMode) as? Number)?.toInt() ?: -1
            res >= 0
        }.getOrDefault(false)
    }

    private fun getStaticInt(className: String, fieldName: String): Int? = runCatching {
        Class.forName(className).getField(fieldName).getInt(null)
    }.getOrNull()

    private fun readTyreKpa(tyreDevice: Any?, area: Int): Int? {
        val raw = callIntWithIntArg(tyreDevice, "getTyrePressureValue", area)
            ?: callDoubleWithIntArg(tyreDevice, "getTyrePressureValue", area)?.toInt()
            ?: return null
        return when {
            raw in 100..400 -> raw
            raw in 10..40 -> raw * 10 // 兼容 0.1bar 单位固件
            else -> null
        }
    }

    private fun getBydInstance(className: String, context: Context): Any? = runCatching {
        val clazz = Class.forName(className)
        clazz.getMethod("getInstance", Context::class.java).invoke(null, context)
    }.getOrNull()

    private fun callInt(target: Any?, methodName: String): Int? = target?.let {
        runCatching { (it.javaClass.getMethod(methodName).invoke(it) as? Number)?.toInt() }.getOrNull()
    }

    private fun callDouble(target: Any?, methodName: String): Double? = target?.let {
        runCatching { (it.javaClass.getMethod(methodName).invoke(it) as? Number)?.toDouble() }.getOrNull()
    }

    private fun callIntWithIntArg(target: Any?, methodName: String, arg: Int): Int? = target?.let {
        runCatching {
            (it.javaClass.getMethod(methodName, Int::class.javaPrimitiveType).invoke(it, arg) as? Number)?.toInt()
        }.getOrNull()
    }

    private fun callDoubleWithIntArg(target: Any?, methodName: String, arg: Int): Double? = target?.let {
        runCatching {
            (it.javaClass.getMethod(methodName, Int::class.javaPrimitiveType).invoke(it, arg) as? Number)?.toDouble()
        }.getOrNull()
    }
}
