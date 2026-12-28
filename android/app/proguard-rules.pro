# Room makes each database's generated _Impl by reflection, through its no-argument constructor (WorkManager's
# WorkDatabase among them): keep it regardless of the rules Room's dependencies bring.
-keep class * extends androidx.room.RoomDatabase { <init>(); }
