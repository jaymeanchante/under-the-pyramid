# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in C:\Users\jayme\AppData\Local\Android\Sdk\tools\proguard\proguard-android.txt
# You can edit that file to add rules that are common to all your projects.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If you are using shrinking, obfuscation, and optimization, you will want to
# add ProGuard rules to your project to fix any issues that arise.
#
# Most libraries include their own ProGuard rules, which are automatically
# applied by the Android Gradle plugin.  You do not need to add anything
# to this file for these libraries.
#
# You can have a look at the generated ProGuard rules for your build, by
# looking at the following files:
# * C:\Users\jayme\repos\under-the-pyramid\app\build\outputs\mapping\release\rules.txt
# * C:\Users\jayme\repos\under-the-pyramid\app\build\outputs\mapping\release\seeds.txt
# * C:\Users\jayme\repos\under-the-pyramid\app\build\outputs\mapping\release\usage.txt

-keep class com.google.gson.stream.** { *; }
-keep class com.google.gson.** { *; }
