package com.twosigma.beakerx;

import com.twosigma.beakerx.kernel.BxKernelRunner;
import com.twosigma.beakerx.kernel.CloseKernelAction;
import com.twosigma.beakerx.kernel.Kernel;
import com.twosigma.beakerx.kernel.KernelSocketsFactory;
import com.twosigma.beakerx.message.Message;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static com.twosigma.beakerx.evaluator.EvaluatorResultTestWatcher.waitForIdleMessage;
import static com.twosigma.beakerx.evaluator.EvaluatorResultTestWatcher.waitForResult;
import static com.twosigma.beakerx.scala.magic.command.EnableSparkSupportMagicCommand.ENABLE_SPARK_SUPPORT;
import static org.assertj.core.api.Assertions.assertThat;

class SparkMagicIntegrationTest extends KernelSetUpFixtureTest {

  SparkMagicIntegrationTest() {
    super(new BxKernelRunner());
  }

  @Override
  protected Kernel createKernel(String sessionId, KernelSocketsFactory kernelSocketsFactory,
                                CloseKernelAction closeKernelAction) {
    return KernelFactoryFixtureSetup.createKernel(sessionId, kernelSocketsFactory, closeKernelAction);
  }

  @Test
  @Timeout(value = 90, unit = TimeUnit.SECONDS)
  void initializesSparkSessionThroughMagic() throws Exception {
    String code = ENABLE_SPARK_SUPPORT + " --noUI\n"
        + "import org.apache.spark.sql.SparkSession\n"
        + "SparkSession.builder.master(\"local[1]\").appName(\"BeakerXTest\")";

    getKernelSocketsService().handleMsg(MessageFactoryTest.getExecuteRequestMessage(code));
    Optional<Message> idle = waitForIdleMessage(getKernelSocketsService().getKernelSockets());
    assertThat(idle)
        .withFailMessage("Spark magic did not become idle; messages: %s",
            getKernelSocketsService().getPublishedMessages())
        .isPresent();

    getKernelSocketsService().handleMsg(MessageFactoryTest.getExecuteRequestMessage("spark.version"));
    Optional<Message> result = waitForResult(getKernelSocketsService().getKernelSockets());
    assertThat(result)
        .withFailMessage("Spark version evaluation produced no result; messages: %s",
            getKernelSocketsService().getPublishedMessages())
        .isPresent();
    assertThat(result.get().getContent().toString()).contains("4.2.1");
  }
}
