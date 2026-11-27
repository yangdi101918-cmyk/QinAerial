-keep class com.qinplus.qinaerial.media.MediaBridgeService { *; }
-keep class com.qinplus.qinaerial.guard.HomeGuardService { *; }
-keep class com.qinplus.qinaerial.receiver.BootWakeReceiver { *; }
-keep class com.qinplus.qinaerial.byd.BydVehicleBridge { *; }

-dontwarn android.hardware.bydauto.**
-keep class android.hardware.bydauto.** { *; }

-dontwarn fi.iki.elonen.**
-keep class fi.iki.elonen.** { *; }
