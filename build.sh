if [ -z "$1" ]; then
  echo "Usage: $0 <service-name>"
  echo "Example: $0 shop-service"
  exit 1
fi

SERVICE_NAME=$1

if [ ! -d "$SERVICE_NAME" ]; then
  echo "Folder for service '$SERVICE_NAME' not found!"
  exit 1
fi

echo "Building and restarting service: $SERVICE_NAME"

pushd $SERVICE_NAME || exit
echo "Running Maven build..."
mvn clean package -DskipTests
popd || exit

echo "Building Docker image for $SERVICE_NAME..."
docker compose build $SERVICE_NAME

echo "Restarting $SERVICE_NAME..."
docker compose up -d $SERVICE_NAME

echo "Service $SERVICE_NAME successfully updated and restarted"
