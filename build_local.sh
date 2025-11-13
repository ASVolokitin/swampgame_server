if [ -z "$1" ]; then
    echo "Error: No service name provided."
    echo "Usage: $0 <service-folder>"
    exit 1
fi

SERVICE_DIR="$1"
JAVA_BIN="/usr/lib/jvm/java-21-openjdk/bin/java"
ENV_FILE=".env"

if [ ! -d "$SERVICE_DIR" ]; then
    echo "Error: Directory '$SERVICE_DIR' does not exist."
    exit 1
fi

if [ -f "$ENV_FILE" ]; then
    echo "Loading environment variables from $ENV_FILE..."
    export $(grep -v '^#' "$ENV_FILE" | xargs)
else
    echo "No $ENV_FILE found. Running without it."
fi

cd "$SERVICE_DIR" || exit 1

echo "Building $SERVICE_DIR..."
mvn clean package -DskipTests

JAR_FILE=$(find target -name "*.jar" | head -n 1)
if [ ! -f "$JAR_FILE" ]; then
    echo "Error: JAR file not found!"
    exit 1
fi

echo "Starting $SERVICE_DIR..."
"$JAVA_BIN" -jar "$JAR_FILE"
