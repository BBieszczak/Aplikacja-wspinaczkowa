# Reguły ProGuard / R8 dla wersji release aplikacji Wspinaczka

# Zachowanie klas org.json (wbudowane w Android SDK)
-keepattributes Signature, InnerClasses, EnclosingMethod

# Zachowanie wartości enumów używanych w zapisie/odczycie kopii zapasowych JSON i preferencji
-keepclassmembers enum pl.ur.wspinaczka.data.* {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Usuwanie logów debugowych w buildzie produkcyjnym
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
}
