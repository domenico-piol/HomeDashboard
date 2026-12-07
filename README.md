# HomeDashboard

Bla bla...


## Building the application
Make sure to start Podman with
```shell script
podman machine set --memory 8192
```
or the build will fail with an out-of-memory error.

Build with:
```shell script
task build
```

### Create the container image
```shell script
task create-image
```


## Running the application
### In dev-mode
You can run your application in dev mode that enables live coding using:

```shell script
task run-dev
```

Accessible at: <http://localhost/index/bla>.


### In Podman mode

You can run your application in dev mode that enables live coding using:

```shell script
task run-podman
```

Accessible at: <http://localhost/index/bla>.
