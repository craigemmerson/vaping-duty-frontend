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
import uk.gov.hmrc.vapingdutyreturns.forms.returns.SpoiltAdjustmentFormProvider
import uk.gov.hmrc.vapingdutyreturns.models.returns.{ReturnPeriod, SpoiltAdjustment}
import org.apache.pekko.http.scaladsl.model.HttpResponse
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.when
import org.scalatestplus.mockito.MockitoSugar
import uk.gov.hmrc.vapingdutyreturns.pages.returns.{SelectedPeriodPage, SpoiltAdjustmentsPage}
import play.api.inject.bind
import play.api.test.FakeRequest
import play.api.test.Helpers._
import services.UserAnswersService
import views.html.returns.SpoiltAdjustmentView

import scala.concurrent.Future

class SpoiltAdjustmentControllerSpec extends SpecBase with MockitoSugar {

  private lazy val spoiltAdjustmentRoute = controllers.returns.routes.SpoiltAdjustmentController.show().url

  val formProvider = new SpoiltAdjustmentFormProvider()
  val form = formProvider()

  private val testPeriod = ReturnPeriod(2027, 1, BigDecimal("1000.00"))

  "SpoiltAdjustment Controller" - {

    "must return OK and the correct view for a GET when period is selected" in {

      val mockUserAnswersService = mock[UserAnswersService]

      val userAnswers = emptyUserAnswers.set(SelectedPeriodPage, testPeriod).success.value

      when(mockUserAnswersService.get(any[String]())(any())).thenReturn(Future.successful(Right(userAnswers)))

      val application = applicationBuilder(userAnswers = Some(userAnswers))
        .overrides(bind[UserAnswersService].toInstance(mockUserAnswersService))
        .build()

      running(application) {
        val request = FakeRequest(GET, spoiltAdjustmentRoute)

        val result = route(application, request).value

        val view = application.injector.instanceOf[SpoiltAdjustmentView]

        status(result) mustEqual OK
        contentAsString(result) mustEqual view(form, testPeriod)(request, messages(application)).toString
      }
    }

    "must redirect to PeriodSelectSpoilt when no period is selected on GET" in {

      val mockUserAnswersService = mock[UserAnswersService]

      when(mockUserAnswersService.get(any[String]())(any())).thenReturn(Future.successful(Right(emptyUserAnswers)))

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
        .overrides(bind[UserAnswersService].toInstance(mockUserAnswersService))
        .build()

      running(application) {
        val request = FakeRequest(GET, spoiltAdjustmentRoute)

        val result = route(application, request).value

        status(result) mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual controllers.returns.routes.PeriodSelectSpoiltController.show().url
      }
    }

    "must add adjustment to list and redirect to AdditionalAdjustmentsSpoilt when valid data is submitted" in {

      val mockUserAnswersService = mock[UserAnswersService]

      val userAnswers = emptyUserAnswers.set(SelectedPeriodPage, testPeriod).success.value

      when(mockUserAnswersService.get(any[String]())(any())).thenReturn(Future.successful(Right(userAnswers)))
      when(mockUserAnswersService.set(any())(any())).thenReturn(Future.successful(Right(HttpResponse())))

      val application = applicationBuilder(userAnswers = Some(userAnswers))
        .overrides(bind[UserAnswersService].toInstance(mockUserAnswersService))
        .build()

      running(application) {
        val request = FakeRequest(POST, spoiltAdjustmentRoute)
          .withFormUrlEncodedBody(("volumeMl", "500.50"))

        val result = route(application, request).value

        status(result) mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual controllers.returns.routes.AdditionalAdjustmentsSpoiltController.show().url
      }
    }

    "must return a Bad Request and errors when invalid data is submitted" in {

      val mockUserAnswersService = mock[UserAnswersService]

      val userAnswers = emptyUserAnswers.set(SelectedPeriodPage, testPeriod).success.value

      when(mockUserAnswersService.get(any[String]())(any())).thenReturn(Future.successful(Right(userAnswers)))

      val application = applicationBuilder(userAnswers = Some(userAnswers))
        .overrides(bind[UserAnswersService].toInstance(mockUserAnswersService))
        .build()

      running(application) {
        val request = FakeRequest(POST, spoiltAdjustmentRoute)
          .withFormUrlEncodedBody(("volumeMl", ""))

        val boundForm = form.bind(Map("volumeMl" -> ""))

        val view = application.injector.instanceOf[SpoiltAdjustmentView]

        val result = route(application, request).value

        status(result) mustEqual BAD_REQUEST
        contentAsString(result) mustEqual view(boundForm, testPeriod)(request, messages(application)).toString
      }
    }

    "must redirect to PeriodSelectSpoilt when no period is selected on POST" in {

      val mockUserAnswersService = mock[UserAnswersService]

      when(mockUserAnswersService.get(any[String]())(any())).thenReturn(Future.successful(Right(emptyUserAnswers)))

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers))
        .overrides(bind[UserAnswersService].toInstance(mockUserAnswersService))
        .build()

      running(application) {
        val request = FakeRequest(POST, spoiltAdjustmentRoute)
          .withFormUrlEncodedBody(("volumeMl", "500.50"))

        val result = route(application, request).value

        status(result) mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual controllers.returns.routes.PeriodSelectSpoiltController.show().url
      }
    }
  }
}