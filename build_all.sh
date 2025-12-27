start_time=$(date +%s)

clear
mvn clean package -DskipTests
 docker compose -f prod-docker-compose.yaml build

end_time=$(date +%s)
elapsed=$(( end_time - start_time ))

echo "================================"
echo "Total build time: ${elapsed} s"
echo "================================"

docker compose -f prod-docker-compose.yaml up

