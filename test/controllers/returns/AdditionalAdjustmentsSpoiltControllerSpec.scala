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
import forms.returns.YesNoFormProvider
import play.api.test.FakeRequest
import play.api.test.Helpers._
import views.html.returns.AdditionalAdjustmentsSpoiltView

class AdditionalAdjustmentsSpoiltControllerSpec extends SpecBase {

  private lazy val additionalAdjustmentsSpoiltRoute = controllers.returns.routes.AdditionalAdjustmentsSpoiltController.show().url

  val formProvider = new YesNoFormProvider()
  val form = formProvider("additionalAdjustmentsSpoilt.error.required")

  "AdditionalAdjustmentsSpoilt Controller" - {

    "must return OK and the correct view for a GET" in {

      val application = applicationBuilder(userAnswers = None).build()

      running(application) {
        val request = FakeRequest(GET, additionalAdjustmentsSpoiltRoute)

        val result = route(application, request).value

        val view = application.injector.instanceOf[AdditionalAdjustmentsSpoiltView]

        status(result) mustEqual OK
        contentAsString(result) mustEqual view(form)(request, messages(application)).toString
      }
    }

    "must redirect to PeriodSelectSpoilt when valid data is submitted with Yes" in {

      val application = applicationBuilder(userAnswers = None).build()

      running(application) {
        val request = FakeRequest(POST, additionalAdjustmentsSpoiltRoute)
          .withFormUrlEncodedBody(("value", "true"))

        val result = route(application, request).value

        status(result) mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual controllers.returns.routes.PeriodSelectSpoiltController.show().url
      }
    }

    "must redirect to SpoiltAdjustmentsSummary when valid data is submitted with No" in {

      val application = applicationBuilder(userAnswers = None).build()

      running(application) {
        val request = FakeRequest(POST, additionalAdjustmentsSpoiltRoute)
          .withFormUrlEncodedBody(("value", "false"))

        val result = route(application, request).value

        status(result) mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual controllers.returns.routes.SpoiltAdjustmentsSummaryController.show().url
      }
    }

    "must return a Bad Request and errors when invalid data is submitted" in {

      val application = applicationBuilder(userAnswers = None).build()

      running(application) {
        val request = FakeRequest(POST, additionalAdjustmentsSpoiltRoute)
          .withFormUrlEncodedBody(("value", ""))

        val boundForm = form.bind(Map("value" -> ""))

        val view = application.injector.instanceOf[AdditionalAdjustmentsSpoiltView]

        val result = route(application, request).value

        status(result) mustEqual BAD_REQUEST
        contentAsString(result) mustEqual view(boundForm)(request, messages(application)).toString
      }
    }
  }
}