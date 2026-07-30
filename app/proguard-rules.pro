# CameraX
-keep class androidx.camera.** { *; }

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
