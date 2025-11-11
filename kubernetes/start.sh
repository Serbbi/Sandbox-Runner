echo "Starting the helmest project ever frfr *dab*"

sudo kubectl apply -f mongo/sealed-secrets.yaml
sudo kubectl apply -f rabbitmq/sealed-secrets.yaml

helmfile apply
