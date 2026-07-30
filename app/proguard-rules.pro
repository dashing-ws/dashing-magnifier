# CameraX needs no keep rules here. Its modules ship their own consumer rules —
# camera-core/camera-camera2 keep exactly what reflection requires (Quirk subclasses
# and friends), and camera-view/-lifecycle/-video/-camera2-pipe ship deliberately
# empty rules stating the library is safe to shrink.
#
# A blanket `-keep class androidx.camera.** { *; }` used to live here. It left 2609
# CameraX classes unshrunk and unobfuscated, which is what Play's "Improve your app's
# memory and performance with R8 optimization" insight reports.

# Room, reached transitively:
#   glance-appwidget -> glance -> work-runtime 2.7.1 -> room-runtime 2.2.5
#
# Room instantiates its generated `<Database>_Impl` reflectively with
# Class.newInstance(). room-runtime 2.2.5 ships only
#     -keep class * extends androidx.room.RoomDatabase
# which preserves the class but not its no-arg constructor. R8 9.x (AGP 9) shrinks
# that constructor away, so newInstance() throws InstantiationException and the
# process dies during Application bind, before any UI:
#     Unable to get provider androidx.startup.InitializationProvider
#     -> Failed to create an instance of androidx.work.impl.WorkDatabase
#
# Newer room-runtime fixed its own rule to include `{ void <init>(); }`; this
# mirrors that fix until Glance pulls in a newer Room. Guarded by
# scripts/verify-release-shrink.sh.
-keep class * extends androidx.room.RoomDatabase { void <init>(); }
