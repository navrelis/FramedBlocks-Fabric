# Lead notes: port to all Fabric versions 1.19 to 26.4
Board: plan.md "Session 24". Shared Gradle runner: F:/wt/fb-gradle.sh (4 Gradle slots, 2 client slots, waits at 8 Java processes).
Reference refs restored from the backup bundle: refs/backup/*.
- Gradle runner: 9 idle Gradle daemons kept the Java count at 14 (28 GB free, 17 % CPU), so the limit of 8 Java processes delays each run by up to 10 minutes. Changing that limit needs the approval of the user.
- 26.2, 26.3 and 26.4 have no fresh waiting worker left (fabric-262, 263b, 264 were used for 26.1): start new ones in the next turn the user begins.
