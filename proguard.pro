-injars build/asha-raw.jar
-outjars build/asha-verified.jar

-libraryjars mobile/lib/cldcapi11.jar
-libraryjars mobile/lib/midpapi20.jar

-dontshrink
-dontoptimize
-dontobfuscate

-microedition

-keep public class AshaBrowser {
    public *;
}

-libraryjars mobile/lib/jsr75.jar
