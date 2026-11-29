/*
 * Copyright 2018 TWO SIGMA OPEN SOURCE, LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 */
package com.twosigma.beakerx.scala.evaluator

import java.io.PrintWriter

import scala.tools.nsc.Settings
import scala.tools.nsc.interpreter.IMain
import scala.tools.nsc.interpreter.shell.ReplReporterImpl

/** Scala 2.13 REPL adapter used by the kernel evaluator. */
class ScalaInterpreter(settings: Settings, out: PrintWriter)
  extends IMain(settings, new ReplReporterImpl(settings, out))
