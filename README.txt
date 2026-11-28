DARK HORROR MOD - Fabric 1.21.11
=================================
BUILD KAISE KAREIN
1. Java 21 install karo.
2. https://fabricmc.net/develop/template/ pe jao, Minecraft 1.21.11 select karke
   template download karo (Mojang mappings). Usme se ye files apne project me le lo:
   gradlew, gradlew.bat, gradle/ folder.  (Ye wrapper files is zip me nahi hain.)
3. Is project ke saare files wahan paste/replace karo (src folder, build.gradle,
   gradle.properties, settings.gradle).
4. gradle.properties me versions fabricmc.net/develop se match kar lo.
5. Terminal: ./gradlew build   (Windows: gradlew build)
6. build/libs/darkhorror-1.0.0.jar ko mods folder me daalo (Fabric API bhi chahiye).

EDIT KAISE KAREIN
- Saari settings: src/main/java/com/example/darkhorror/HorrorConfig.java
- Light wali items: DynamicLights.java (LIGHT_ITEMS list)
- Sleep scare: SleepScare.java
- Screen effects/face/RUN: DarkHorrorClient.java
