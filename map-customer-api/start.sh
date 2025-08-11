java -jar -javaagent:transmittable-thread-local-2.14.2.jar -Dspring.profiles.active=$ACTIVE_PROFILE map-customer-api.jar  \
  -Xlog:gc*:file=/opt/logs/gc.log:time,tags:filecount=10,filesize=100m \
  -XX:-OmitStackTraceInFastThrow -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=/opt/logs/java_heapdump.hprof \
  -XX:-UseLargePages \
  -XX:+UseG1GC -XX:MaxGCPauseMillis=200 -XX:G1ReservePercent=20 -XX:InitiatingHeapOccupancyPercent=35 \
  -Xbootclasspath/a:transmittable-thread-local-2.14.2.jar
