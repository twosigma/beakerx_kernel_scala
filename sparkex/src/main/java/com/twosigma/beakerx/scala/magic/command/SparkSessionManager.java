package com.twosigma.beakerx.scala.magic.command;

import com.twosigma.beakerx.kernel.magic.command.outcome.MagicCommandOutcomeItem;
import com.twosigma.beakerx.kernel.magic.command.outcome.MagicCommandOutput;
import com.twosigma.beakerx.kernel.msg.MessageCreator;

import java.util.concurrent.Callable;

/** Owns the single Spark session startup lifecycle for one Scala kernel. */
final class SparkSessionManager {
  enum State { NOT_STARTED, STARTING, READY, ERROR }

  private State state = State.NOT_STARTED;

  synchronized State state() {
    return state;
  }

  synchronized MagicCommandOutcomeItem start(Callable<MagicCommandOutcomeItem> startup) {
    if (state == State.READY) {
      return new MagicCommandOutput(MagicCommandOutput.Status.OK, MessageCreator.get());
    }
    if (state == State.STARTING) {
      return new MagicCommandOutput(MagicCommandOutput.Status.ERROR,
          "Spark session startup is already in progress.", MessageCreator.get());
    }

    state = State.STARTING;
    try {
      MagicCommandOutcomeItem result = startup.call();
      state = result.getStatus() == MagicCommandOutcomeItem.Status.OK
          ? State.READY : State.ERROR;
      return result;
    } catch (Exception e) {
      state = State.ERROR;
      return new MagicCommandOutput(MagicCommandOutput.Status.ERROR,
          "Spark session startup failed: " + e.getMessage(), MessageCreator.get());
    }
  }
}
