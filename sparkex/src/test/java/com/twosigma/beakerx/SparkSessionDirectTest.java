package com.twosigma.beakerx;

import org.apache.spark.sql.SparkSession;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SparkSessionDirectTest {

  @Test
  void createsSparkSessionWithBundledSpark() {
    SparkSession spark = SparkSession.builder()
        .master("local[1]")
        .appName("BeakerXDirectSparkTest")
        .getOrCreate();
    try {
      assertThat(spark.version()).isEqualTo("4.2.1");
    } finally {
      spark.stop();
    }
  }
}
