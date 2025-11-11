start_time=$(date +%s)

mvn clean package -DskipTests
docker compose build

end_time=$(date +%s)
elapsed=$(( end_time - start_time ))

echo "================================"
echo "Total build time: ${elapsed} s"
echo "================================"

docker compose up -d

