docker build -t amosunfemi/ecv-payee -f Dockerfile.payee .
docker build -t amosunfemi/ecv-payer -f Dockerfile.payer .

docker login

docker push amosunfemi/ecv-payee