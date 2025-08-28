# bcs-native-java-lambda-servlet-sandbox

This project uses Quarkus, the Supersonic Subatomic Java Framework.

If you want to learn more about Quarkus, please visit its website: <https://quarkus.io/>.

## Running the application in dev mode

You can run your application in dev mode that enables live coding using:

```shell script
./mvnw quarkus:dev
```

> **_NOTE:_**  Quarkus now ships with a Dev UI, which is available in dev mode only at <http://localhost:8080/q/dev/>.

## Packaging and running the application

The application can be packaged using:

```shell script
./mvnw package
```

It produces the `quarkus-run.jar` file in the `target/quarkus-app/` directory.
Be aware that it’s not an _über-jar_ as the dependencies are copied into the `target/quarkus-app/lib/` directory.

The application is now runnable using `java -jar target/quarkus-app/quarkus-run.jar`.

If you want to build an _über-jar_, execute the following command:

```shell script
./mvnw package -Dquarkus.package.jar.type=uber-jar
```

The application, packaged as an _über-jar_, is now runnable using `java -jar target/*-runner.jar`.

## Creating a native executable

You can create a native executable using:

```shell script
./mvnw package -Dnative
```

Or, if you don't have GraalVM installed, you can run the native executable build in a container using:

```shell script
./mvnw package -Dnative -Dquarkus.native.container-build=true
```

You can then execute your native executable with: `./target/bcs-native-java-lambda-servlet-sandbox-1.0.0-SNAPSHOT-runner`

If you want to learn more about building native executables, please consult <https://quarkus.io/guides/maven-tooling>.

## AWS Lambda Deployment

### Building and Deploying Native Image

To build a native executable optimized for AWS Lambda ARM64 architecture:

```shell script
./mvnw package -Dnative -DskipTests -Dquarkus.native.container-build=true
```

This creates:
- `target/bcs-native-java-lambda-servlet-sandbox-1.0.0-SNAPSHOT-runner` - Native executable (55MB)
- `target/function.zip` - Lambda deployment package

### Uploading to AWS Lambda

Update your existing Lambda function with the native code:

```shell script
aws lambda update-function-code \
  --function-name bcs-native-java-lambda-sandbox \
  --zip-file fileb://target/function.zip \
  --architectures arm64

aws lambda update-function-configuration \
  --function-name bcs-native-java-lambda-sandbox \
  --handler io.quarkus.amazon.lambda.runtime.QuarkusStreamHandler::handleRequest \
  --environment Variables='{DISABLE_SIGNAL_HANDLERS=true}'
```

### Testing the Lambda Function

Create a test payload file (`test-payload.json`):

```json
{
  "version": "2.0",
  "routeKey": "GET /hello/{name}",
  "rawPath": "/hello/world",
  "rawQueryString": "",
  "headers": {
    "accept": "text/plain",
    "host": "example.com"
  },
  "requestContext": {
    "http": {
      "method": "GET",
      "path": "/hello/world",
      "protocol": "HTTP/1.1",
      "sourceIp": "127.0.0.1"
    }
  },
  "isBase64Encoded": false
}
```

Invoke the function:

```shell script
aws lambda invoke \
  --function-name bcs-native-java-lambda-sandbox \
  --payload file://test-payload.json \
  --cli-binary-format raw-in-base64-out \
  response.json

cat response.json
```

Expected response:
```json
{
  "statusCode": 200,
  "headers": {
    "content-length": "28",
    "Content-Type": "text/plain;charset=UTF-8"
  },
  "body": "Hello world from AWS Lambda!"
}
```

### Performance Benefits

The native image provides significant performance improvements:
- **Cold start**: ~164ms (vs ~2-3s for JVM)
- **Memory usage**: ~65MB (vs ~128MB+ for JVM)
- **Package size**: 55MB native executable

## Related Guides

- AWS Lambda HTTP ([guide](https://quarkus.io/guides/aws-lambda-http)): Allow applications written for a servlet container to run in AWS Lambda
