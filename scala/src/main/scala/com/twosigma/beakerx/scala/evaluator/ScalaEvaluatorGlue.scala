/*
 *  Copyright 2014-2017 TWO SIGMA OPEN SOURCE, LLC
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

package com.twosigma.beakerx.scala.evaluator

import java.net.URL

import com.twosigma.beakerx.TryResult
import com.twosigma.beakerx.autocomplete.AutocompleteResult
import com.twosigma.beakerx.jvm.`object`.{EvaluationObject, SimpleEvaluationObject}
import com.twosigma.beakerx.mimetype.MIMEContainer
import com.twosigma.beakerx.scala.Comments
import com.twosigma.beakerx.scala.evaluator.ScalaEvaluatorGlue.INPUT_IS_INCOMPLETE

import scala.tools.nsc.Settings
import scala.tools.nsc.interpreter.Results.{Error, Incomplete, Success}

case class ResetState(val state: String);

class ScalaEvaluatorGlue(val cl: ClassLoader, var cp: String, val replClassdir: String) {

  val settings = {
    val s = new Settings()
    s.processArguments(List("-Yrepl-class-based", "-Yrepl-outdir", replClassdir), true)
    s.classpath.value = cp
    s.usejavacp.value = true
    s.termConflict.value = "package"
    s.embeddedDefaults(cl)
    s
  }

  def addUrlsToClassPath(url: URL): Unit = {
    interpreter.addUrlsToClassPath(url)
  }

  private val baos = new java.io.ByteArrayOutputStream()

  var interpreter = {
    var i = new ScalaInterpreter(settings, new java.io.PrintWriter(baos))
    i
  }

  private def getOut: Any = {
    try {
      interpreter.lastRequest.lineRep.call("$result")
    } catch {
      case _: NoSuchElementException => baos.toString()
      case e: Exception =>
        try {
          val lvo = interpreter.valueOfTerm(interpreter.mostRecentVar)
          lvo match {
            case None => baos.toString()
            case Some(ResetState("reset")) => baos.toString()
            case Some(value) => value
          }
        } catch {
          case _: Throwable => baos.toString()
        }
    }
  }

  def addImport(name: String): Boolean = {
    baos.reset()
    try {
      interpreter.interpret("import " + name) match {
        case Success => true
        case _ => false
      }
    } catch {
      case ex: Throwable => false
    }
  }

  def addImports(names: Array[String]): Boolean = {
    // There's an issue in the Scala interpreter involving long import lists (scala/bug#10956).
    // Import the list in chunks.
    names.grouped(32).forall(importGroup => addImport(importGroup.mkString(", ")))
  }

  def evaluate2(code: String): String = {
    baos.reset()
    try {
      interpreter.interpret(code) match {
        case Success => ""
        case Incomplete => INPUT_IS_INCOMPLETE
        case Error => baos.toString()
      }
    } catch {
      case ex: Throwable => ex.toString()
    }
  }

  def evaluate(out: EvaluationObject, code: String): TryResult = {
    if (codeContainOnlyComment(code)) {
      return TryResult.createResult(null)
    }
    var either: TryResult = null
    baos.reset()
    out.started()
    try {
      out.setOutputHandler()
      interpreter.interpret(code) match {
        case Success => {
          if (shouldHideResult()) {
            either = TryResult.createResult(MIMEContainer.HIDDEN)
          } else {
            val value = getOut.asInstanceOf[Object]
            either = TryResult.createResult(value)
          }
        }
        case Incomplete => {
          if (codeContainOnlyComment(code)) {
            either = TryResult.createResult(null)
          } else {
            either = TryResult.createError(INPUT_IS_INCOMPLETE)
          }
        }
        case Error => {
          either = TryResult.createError(baos.toString())
        }
      }
    } catch {
      case ex: Throwable => {
        either = TryResult.createError(ex.getMessage())
      }
    } finally {
      out.clrOutputHandler()
    }
    either
  }

  private def codeContainOnlyComment(code: String) = {
    val codeWithoutComments: String = Comments.removeComments(code)
    codeWithoutComments.isEmpty
  }

  private def shouldHideResult() = {
    val print = interpreter.lastRequest.lineRep.call("$print").toString.trim
    print.equals("")
  }

  def autocomplete(buf: String, len: Integer): AutocompleteResult = {
    import scala.jdk.CollectionConverters._
    val text = if (buf == null) "" else buf.substring(0, math.min(len, buf.length))
    val start = text.lastIndexWhere(ch => !Character.isJavaIdentifierPart(ch)) + 1
    val prefix = text.substring(start)
    val standardNames = List("List", "ListBuffer", "LazyList", "Map", "Option", "Seq", "Set", "String")
    val declaredNames = "(?m)\\b(?:val|var|def)\\s+([A-Za-z_][A-Za-z0-9_]*)".r
      .findAllMatchIn(text)
      .map(_.group(1))
      .toList
    val names = (interpreter.unqualifiedIds ++ standardNames ++ declaredNames)
      .distinct
      .filter(_.startsWith(prefix))
    new AutocompleteResult(names.asJava, start)
  }
}

object ScalaEvaluatorGlue {
  val INPUT_IS_INCOMPLETE = "Input is incomplete"
}
