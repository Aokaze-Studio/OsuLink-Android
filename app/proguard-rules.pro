-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keep,includedescriptorclasses class net.aokaze.osulink.**$$serializer { *; }
-keepclassmembers class net.aokaze.osulink.** {
    *** Companion;
}
-keepclasseswithmembers class net.aokaze.osulink.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keepattributes RuntimeVisibleAnnotations
-keep class kotlinx.serialization.json.** { *; }
-keepclassmembers class * {
    @kotlinx.serialization.SerialName <fields>;
}

-keepattributes Signature, RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations, InnerClasses, EnclosingMethod
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
-keep class okhttp3.Response { *; }
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-keep class okio.** { *; }

-keep class net.openid.appauth.** { *; }
-dontwarn net.openid.appauth.**

-keep public class * extends android.app.Activity
-keep public class * extends android.app.Application
-keepattributes SourceFile,LineNumberTable

-keep class net.aokaze.osulink.data.model.** { *; }
-keep class net.aokaze.osulink.data.skills.** { *; }
-keep class net.aokaze.osulink.feature.auth.** { *; }
-keep class net.aokaze.osulink.data.remote.WorkerApi { *; }
-keep class net.aokaze.osulink.data.remote.WorkerConfig { *; }
-keep class net.aokaze.osulink.data.local.TokenStore { *; }
-keep class net.aokaze.osulink.data.medal.MedalData { *; }
-keep class net.aokaze.osulink.data.medal.MedalDisplay { *; }
-keepclassmembers enum net.aokaze.osulink.feature.auth.AuthStatus { *; }
-keep class net.aokaze.osulink.core.navigation.Routes { *; }
-keep class net.aokaze.osulink.core.theme.OsuColors { *; }
-keep class net.aokaze.osulink.core.util.AppLanguage { *; }
-keep class net.aokaze.osulink.core.util.AppStrings { *; }
-keep class net.aokaze.osulink.core.util.** { *; }
-keep class net.aokaze.osulink.widget.** { *; }
-keep class net.aokaze.osulink.feature.update.** { *; }

-keep class net.openid.appauth.AuthorizationRequest { *; }
-keep class net.openid.appauth.AuthorizationResponse { *; }
-keep class net.openid.appauth.AuthorizationException { *; }
-keep class net.openid.appauth.TokenResponse { *; }
-keep class net.openid.appauth.PendingIntentWrapper { *; }

-keep class okhttp3.** { *; }
-keep class okio.** { *; }
-keep interface net.aokaze.osulink.data.remote.OsuApi { *; }
-keepclassmembers,allowshrinking,allowobfuscation class * {
    @retrofit2.http.* <methods>;
}
-keep class kotlinx.serialization.json.** { *; }
-keep class retrofit2.converter.kotlinx.serialization.** { *; }

-keep class androidx.security.crypto.** { *; }

-keep class androidx.work.** { *; }
-keep class net.aokaze.osulink.widget.WidgetRefreshWorker { *; }
-keep class net.aokaze.osulink.widget.BootReceiver { *; }

-keep class coil.** { *; }

-keep class com.caverock.androidsvg.** { *; }

-keep class com.google.zxing.** { *; }

-keep class androidx.media3.** { *; }

-keep public class * extends android.app.Activity
-keep public class * extends android.app.Application
-keep public class * extends android.app.Service
-keep public class * extends android.content.BroadcastReceiver

-keep class net.aokaze.osulink.R$* { *; }
-keepclassmembers class net.aokaze.osulink.R$* {
    <fields>;
}

-keep class androidx.browser.** { *; }

-keepattributes SourceFile,LineNumberTable
-keepattributes Signature,InnerClasses,Exceptions
-ignorewarnings
