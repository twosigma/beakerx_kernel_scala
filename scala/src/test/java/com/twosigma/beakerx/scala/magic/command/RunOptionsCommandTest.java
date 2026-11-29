
/*
 *  Copyright 2018 TWO SIGMA OPEN SOURCE, LLC
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *         http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */
package com.twosigma.beakerx.scala.magic.command;

import com.twosigma.beakerx.KernelTest;
import com.twosigma.beakerx.kernel.msg.JupyterMessages;
import com.twosigma.beakerx.message.Header;
import com.twosigma.beakerx.message.Message;
import com.twosigma.beakerx.scala.ScalaKernelTestFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class RunOptionsCommandTest {

  public static final String SPARK_VERSION = "2.3.1";
  private RunOptionsCommand sut;
  private KernelTest kernel;
  private EnableSparkSupportOptionsTest.EnableSparkSupportActionMock sparkSupportActionOptions;

  @AfterEach
  public void tearDown() {
    kernel.exit();
  }

  @BeforeEach
  public void setUp() {
    this.kernel = ScalaKernelTestFactory.getKernel();
    sparkSupportActionOptions = new EnableSparkSupportOptionsTest.EnableSparkSupportActionMock();
    EnableSparkSupportOptions enableSparkSupportOptions = new EnableSparkSupportOptions(sparkSupportActionOptions);
    sut = new RunOptionsCommand(enableSparkSupportOptions, "%%spark -v " + SPARK_VERSION, new Message(new Header(JupyterMessages.COMM_MSG, "id1")));
  }

  @Test
  public void shouldRunSparkVersionOption() {
    //given
    //when
    sut.run();
    //then
    assertThat(sparkSupportActionOptions.sparkLoaded).isTrue();
    assertThat(sparkSupportActionOptions.versionLoaded).isEqualTo(SPARK_VERSION);
  }
}
