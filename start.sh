
# 打印arg参数的值
echo "可选环境：test（默认），dev，prod"

# 初始化变量
env="test"

# 循环遍历所有参数
for arg in "$@"
do
    case $arg in
        --env=*) # 查找以 --arg= 开头的参数
            env="${arg#*=}" # 提取等号后面的值
            shift # 移除已经处理的参数
            ;;
        *) # 其他参数
            shift # 继续处理下一个参数
            ;;
    esac
done

# 打印arg参数的值
echo "当前环境为: $env"

echo "编译打包"
# 编译打包
mvn clean package -Dmaven.test.skip=true

echo "编译打包完成"


echo "复制ttl到项目中"
cp -f ./transmittable-thread-local-2.14.2.jar ./map-customer-api
cp -f ./transmittable-thread-local-2.14.2.jar ./map-customer-job

echo  "构建api镜像"
# 切换到Dockerfile所在目录
cd ./map-customer-api
# 构建镜像
docker build --build-arg PROFILE=$env -t map-customer-api .

echo  "构建job镜像"
cd ../map-customer-job
docker build --build-arg PROFILE=$env -t map-customer-job .

cd ../

echo "构建镜像完成"

if [ "$env" = "test" ]; then
    # 编译打包
    echo "停止旧服务"
    docker-compose down

    echo "启动服务"
    # 启动服务
    docker-compose up -d
elif [ "$env" = "prod" ]; then
    echo "停止旧服务"
    docker-compose -f docker-compose-prod.yaml down

    echo "启动服务"
    # 启动服务
    docker-compose -f docker-compose-prod.yaml up -d
elif [ "$env" = "dev" ]; then
    echo "当前环境为: $env"
else
    echo "环境变量env未设置或设置值无效，脚本将停止执行"
    exit 1
fi

echo "启动服务完成"

docker container ls


