<!--
    Copyright 2020 TWO SIGMA OPEN SOURCE, LLC

    Licensed under the Apache License, Version 2.0 (the "License");
    you may not use this file except in compliance with the License.
    You may obtain a copy of the License at

           http://www.apache.org/licenses/LICENSE-2.0

    Unless required by applicable law or agreed to in writing, software
    distributed under the License is distributed on an "AS IS" BASIS,
    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
    See the License for the specific language governing permissions and
    limitations under the License.
-->

<img width="900" alt="banner" src="https://user-images.githubusercontent.com/963093/34594978-31d70312-f1a2-11e7-861c-705a9e932c3c.png">

# BeakerX: Beaker extensions for Jupyter - Scala kernel

BeakerX is a collection of JVM kernels and interactive widgets for
plotting, tables, autotranslation, and other extensions to Jupyter
Notebook.

This repository contains BeakerX kernel for Scala.

Please check the main repositoy for further informations:
[beakerx](https://github.com/twosigma/beakerx)


### Build and Install (Java 17+)

```
./gradlew build
```

The kernel uses Scala 2.13.18 with Apache Spark 4.2.1 support and targets Java 25 by default. Use
`-PjavaVersion=17` for the Java 17 compatibility build.

### Spark Configuration

Spark 4.2.1 and the BeakerX Spark integration are bundled with the kernel. Do
not use `SPARK_HOME` to select a different Spark distribution or jar set.

Set these variables before starting Jupyter when connecting to a configured
cluster:

```bash
export SPARK_CONF_DIR=/path/to/spark-conf
export HADOOP_CONF_DIR=/path/to/hadoop-conf
export SPARK_HOME=/path/to/spark   # optional fallback for $SPARK_HOME/conf
```

For Windows PowerShell:

```powershell
$env:SPARK_CONF_DIR = "C:\path\to\spark-conf"
$env:HADOOP_CONF_DIR = "C:\path\to\hadoop-conf"
$env:SPARK_HOME = "C:\path\to\spark"
```

`SPARK_CONF_DIR` should contain files such as `spark-defaults.conf` and
`spark-env.sh` where applicable. `HADOOP_CONF_DIR` should contain Hadoop
configuration files such as `core-site.xml`, `hdfs-site.xml`, and
`yarn-site.xml`. If `SPARK_CONF_DIR` is unset and `SPARK_HOME` is set, the
kernel uses `$SPARK_HOME/conf` as the Spark configuration directory. These
variables affect configuration discovery only; Spark jars always come from the
bundled Spark 4.2.1 runtime.

### Browser Acceptance Test

After installing the kernel into the active Python environment, run the
Serenity browser test from the Airlock desktop environment:

```
DISPLAY=:99 ./gradlew :scala:serenityTest
```

The test starts JupyterLab, opens a Scala notebook in Chromium, executes
`6 * 7`, and asserts that the visible result is `42`.

### Kernel Install in Conda (linux and mac)

```
cd ./scala-dist
conda env create -n beakerx -f configuration.yml
conda activate beakerx # For conda versions prior to 4.6, run: source activate beakerx
(pip install -r requirements.txt --verbose)
beakerx_kernel_scala install
cd ..
```
