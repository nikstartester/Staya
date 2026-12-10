plugins {
    alias(libs.plugins.staya.android.baseCfg)
}

android {
    namespace = "com.xando.core.common"
}

dependencies {
    api(libs.kotlinx.coroutines.core)
}
