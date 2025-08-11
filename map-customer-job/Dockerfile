FROM openjdk:17-alpine
MAINTAINER liganma me@liganma.com
ARG PROFILE
ENV ACTIVE_PROFILE=$PROFILE
ENV TZ=Asia/Shanghai
WORKDIR /ROOT
COPY target/map-customer-job.jar /ROOT
COPY transmittable-thread-local-2.14.2.jar /ROOT
COPY start.sh /ROOT
# 切换到阿里云镜像源
RUN sed -i 's/dl-cdn.alpinelinux.org/mirrors.aliyun.com/' /etc/apk/repositories
RUN apk update && \
    apk add --no-cache freetype ttf-dejavu fontconfig \
    fc-cache --force
ENTRYPOINT ["sh", "start.sh"]