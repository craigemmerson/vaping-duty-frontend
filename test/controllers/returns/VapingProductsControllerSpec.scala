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
import forms.returns.VapingProductsFormProvider
import org.apache.pekko.http.scaladsl.model.HttpResponse
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.when
import org.scalatestplus.mockito.MockitoSugar
import pages.returns.VapingProductsPage
import play.api.inject.bind
import play.api.test.FakeRequest
import play.api.test.Helpers._
import services.UserAnswersService
import views.html.returns.VapingProductsView

import scala.concurrent.Future

class VapingProductsControllerSpec extends SpecBase with MockitoSugar {

  private lazy val vapingProductsRoute = controllers.returns.routes.VapingProductsController.show().url

  val formProvider = new VapingProductsFormProvider()
  val form = formProvider()

  "VapingProducts Controller" - {

    "must return OK and the correct view for a GET" in {

      val mockUserAnswersService = mock[UserAnswersService]

      when(mockUserAnswersService.get(any[String]())(any())).thenReturn(Future.successful(Right(emptyUserAnswers)))

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
        .overrides(bind[UserAnswersService].toInstance(mockUserAnswersService))
        .build()

      running(application) {
        val request = FakeRequest(GET, vapingProductsRoute)

        val result = route(application, request).value

        val view = application.injector.instanceOf[VapingProductsView]

        status(result) mustEqual OK
        contentAsString(result) mustEqual view(form)(request, messages(application)).toString
      }
    }

    "must populate the view correctly on a GET when the question has previously been answered" in {

      val mockUserAnswersService = mock[UserAnswersService]

      val userAnswers = emptyUserAnswers.set(VapingProductsPage, BigDecimal("1000.50")).success.value

      when(mockUserAnswersService.get(any[String]())(any())).thenReturn(Future.successful(Right(userAnswers)))

      val application = applicationBuilder(userAnswers = Some(userAnswers))
        .overrides(bind[UserAnswersService].toInstance(mockUserAnswersService))
        .build()

      running(application) {
        val request = FakeRequest(GET, vapingProductsRoute)

        val result = route(application, request).value

        val view = application.injector.instanceOf[VapingProductsView]

        status(result) mustEqual OK
        contentAsString(result) mustEqual view(form.fill(forms.returns.VapingProductsFormData(BigDecimal("1000.50"))))(request, messages(application)).toString
      }
    }

    "must redirect to TaskList when valid data is submitted" in {

      val mockUserAnswersService = mock[UserAnswersService]

      when(mockUserAnswersService.get(any[String]())(any())).thenReturn(Future.successful(Right(emptyUserAnswers)))
      when(mockUserAnswersService.set(any())(any())).thenReturn(Future.successful(Right(HttpResponse())))

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
        .overrides(bind[UserAnswersService].toInstance(mockUserAnswersService))
        .build()

      running(application) {
        val request = FakeRequest(POST, vapingProductsRoute)
          .withFormUrlEncodedBody(("volumeMl", "1000.50"))

        val result = route(application, request).value

        status(result) mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual controllers.returns.routes.TaskListController.show().url
      }
    }

    "must return a Bad Request and errors when invalid data is submitted" in {

      val mockUserAnswersService = mock[UserAnswersService]

      when(mockUserAnswersService.get(any[String]())(any())).thenReturn(Future.successful(Right(emptyUserAnswers)))

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
        .overrides(bind[UserAnswersService].toInstance(mockUserAnswersService))
        .build()

      running(application) {
        val request = FakeRequest(POST, vapingProductsRoute)
          .withFormUrlEncodedBody(("volumeMl", ""))

        val boundForm = form.bind(Map("volumeMl" -> ""))

        val view = application.injector.instanceOf[VapingProductsView]

        val result = route(application, request).value

        status(result) mustEqual BAD_REQUEST
        contentAsString(result) mustEqual view(boundForm)(request, messages(application)).toString
      }
    }

    "must return a Bad Request and errors when zero is submitted" in {

      val mockUserAnswersService = mock[UserAnswersService]

      when(mockUserAnswersService.get(any[String]())(any())).thenReturn(Future.successful(Right(emptyUserAnswers)))

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
        .overrides(bind[UserAnswersService].toInstance(mockUserAnswersService))
        .build()

      running(application) {
        val request = FakeRequest(POST, vapingProductsRoute)
          .withFormUrlEncodedBody(("volumeMl", "0"))

        val boundForm = form.bind(Map("volumeMl" -> "0"))

        val view = application.injector.instanceOf[VapingProductsView]

        val result = route(application, request).value

        status(result) mustEqual BAD_REQUEST
        contentAsString(result) mustEqual view(boundForm)(request, messages(application)).toString
      }
    }
  }
}