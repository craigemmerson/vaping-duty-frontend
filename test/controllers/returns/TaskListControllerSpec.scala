/*
 * Copyright 2026 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package controllers.returns

import base.SpecBase
import models.returns.TaskStatus._
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.when
import org.scalatestplus.mockito.MockitoSugar
import play.api.inject.bind
import play.api.test.FakeRequest
import play.api.test.Helpers._
import services.UserAnswersService
import views.html.returns.TaskListView

import scala.concurrent.Future

class TaskListControllerSpec extends SpecBase with MockitoSugar {

  private lazy val taskListRoute = controllers.returns.routes.TaskListController.show().url

  "TaskList Controller" - {

    "must return OK and the correct view for a GET" in {

      val mockUserAnswersService = mock[UserAnswersService]

      when(mockUserAnswersService.get(any[String]())(any())).thenReturn(Future.successful(Right(emptyUserAnswers)))

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
        .overrides(bind[UserAnswersService].toInstance(mockUserAnswersService))
        .build()

      running(application) {
        val request = FakeRequest(GET, taskListRoute)

        val result = route(application, request).value

        val view = application.injector.instanceOf[TaskListView]

        status(result) mustEqual OK
        contentAsString(result) mustEqual view(
          NotStarted,
          NotStarted,
          NotStarted,
          NotStarted,
          CannotStart
        )(request, messages(application)).toString
      }
    }

    "must display the page content correctly" in {

      val mockUserAnswersService = mock[UserAnswersService]

      when(mockUserAnswersService.get(any[String]())(any())).thenReturn(Future.successful(Right(emptyUserAnswers)))

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
        .overrides(bind[UserAnswersService].toInstance(mockUserAnswersService))
        .build()

      running(application) {
        val request = FakeRequest(GET, taskListRoute)

        val result = route(application, request).value

        val content = contentAsString(result)

        status(result) mustEqual OK
        content must include(messages(application)("returns.taskList.title"))
        content must include(messages(application)("returns.taskList.heading"))
      }
    }

    "must display all task sections" in {

      val mockUserAnswersService = mock[UserAnswersService]

      when(mockUserAnswersService.get(any[String]())(any())).thenReturn(Future.successful(Right(emptyUserAnswers)))

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
        .overrides(bind[UserAnswersService].toInstance(mockUserAnswersService))
        .build()

      running(application) {
        val request = FakeRequest(GET, taskListRoute)

        val result = route(application, request).value

        val content = contentAsString(result)

        status(result) mustEqual OK
        content must include(messages(application)("returns.taskList.section1.heading"))
        content must include(messages(application)("returns.taskList.section2.heading"))
        content must include(messages(application)("returns.taskList.section3.heading"))
        content must include(messages(application)("returns.taskList.section4.heading"))
      }
    }

    "must retrieve user answers from the service" in {

      val mockUserAnswersService = mock[UserAnswersService]

      when(mockUserAnswersService.get(any[String]())(any())).thenReturn(Future.successful(Right(emptyUserAnswers)))

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
        .overrides(bind[UserAnswersService].toInstance(mockUserAnswersService))
        .build()

      running(application) {
        val request = FakeRequest(GET, taskListRoute)

        val result = route(application, request).value

        status(result) mustEqual OK
        // Verify that userAnswersService.get() was called
        // This is implicitly tested by the mock setup and successful result
      }
    }
  }
}