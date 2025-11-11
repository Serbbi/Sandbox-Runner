#!/bin/sh
echo "SETTING NEW APP_URL"
# Load environment variables from the .env file in the root
if [ -f /app/.env ]; then
  export $(cat /app/.env | grep -v '#' | awk '/=/ {print $1}')
fi

# Generate the config.js file dynamically
cat <<EOF > /app/public/config.js
window.env = {
  REACT_APP_BACKEND_URL: "${REACT_APP_BACKEND_URL}",
};
EOF

# Start the server (Nginx)
exec "$@"
