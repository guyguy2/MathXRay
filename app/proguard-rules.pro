# Keep line numbers for crash stack-trace deobfuscation via Play Console mapping.txt.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Preserve entry point and DataStore preference classes.
-keep public class com.happypuppy.mathx_ray.MainActivity
