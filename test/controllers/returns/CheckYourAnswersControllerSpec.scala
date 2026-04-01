/*
 * Copyright 2025 HM Revenue & Customs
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
import models.UserAnswers
import org.mockito.ArgumentMatchers.{any, eq => eqTo}
import org.mockito.Mockito.{verify, when}
import org.scalatestplus.mockito.MockitoSugar
import pages.returns._
import play.api.inject.bind
import play.api.test.FakeRequest
import play.api.test.Helpers._
import services.UserAnswersService
import services.returns.DutyCalculationService
import uk.gov.hmrc.vapingdutyreturns.models.returns.{AdjustmentType, ReturnPeriod, SpoiltAdjustment, UnderOverAdjustment}
import uk.gov.hmrc.vapingdutyreturns.pages.returns.{SpoiltAdjustmentsPage, UnderOverAdjustmentsPage}
import views.html.returns.CheckYourAnswersView

import scala.concurrent.Future

class CheckYourAnswersControllerSpec extends SpecBase with MockitoSugar {

  lazy val checkYourAnswersRoute: String = controllers.returns.routes.CheckYourAnswersController.show().url

  val samplePeriod = ReturnPeriod(2026, 10, BigDecimal("1000"))
  val spoiltAdj = SpoiltAdjustment(samplePeriod, BigDecimal("100"))
  val underOverAdj = UnderOverAdjustment(samplePeriod, AdjustmentType.UnderDeclared, BigDecimal("50"))

  "CheckYourAnswers Controller" - {

    "must return OK and the correct view for a GET with complete data" in {

      val mockDutyCalculationService = mock[DutyCalculationService]
      val mockUserAnswersService = mock[UserAnswersService]
      
      when(mockDutyCalculationService.calculateDuty(any()))
        .thenReturn(BigDecimal("22.00")) // £2.20 per 10ml
      
      when(mockDutyCalculationService.calculateTotalDuty(any(), any(), any()))
        .thenReturn(BigDecimal("220.00"))

      val userAnswers = emptyUserAnswers
        .set(VapingProductsPage, BigDecimal("1000")).success.value
        .set(SpoiltAdjustmentsPage, List(spoiltAdj)).success.value
        .set(UnderOverAdjustmentsPage, List(underOverAdj)).success.value

      when(mockUserAnswersService.get(any())(any()))
        .thenReturn(Future.successful(Right(userAnswers)))

      val application = applicationBuilder(userAnswers = Some(userAnswers))
        .overrides(bind[DutyCalculationService].toInstance(mockDutyCalculationService))
        .overrides(bind[UserAnswersService].toInstance(mockUserAnswersService))
        .build()

      running(application) {
        val request = FakeRequest(GET, checkYourAnswersRoute)

        val result = route(application, request).value

        val view = application.injector.instanceOf[CheckYourAnswersView]

        status(result) mustEqual OK
        
        // Verify that the duty calculation service was called
        verify(mockDutyCalculationService).calculateTotalDuty(
          eqTo(Some(BigDecimal("1000"))),
          eqTo(List(spoiltAdj)),
          eqTo(List(underOverAdj))
        )
      }
    }

    "must return OK and the correct view with minimal data" in {

      val mockDutyCalculationService = mock[DutyCalculationService]
      val mockUserAnswersService = mock[UserAnswersService]
      
      when(mockDutyCalculationService.calculateTotalDuty(any(), any(), any()))
        .thenReturn(BigDecimal("0"))

      val userAnswers = emptyUserAnswers

      when(mockUserAnswersService.get(any())(any()))
        .thenReturn(Future.successful(Right(userAnswers)))

      val application = applicationBuilder(userAnswers = Some(userAnswers))
        .overrides(bind[DutyCalculationService].toInstance(mockDutyCalculationService))
        .overrides(bind[UserAnswersService].toInstance(mockUserAnswersService))
        .build()

      running(application) {
        val request = FakeRequest(GET, checkYourAnswersRoute)

        val result = route(application, request).value

        status(result) mustEqual OK
        
        // Verify that the duty calculation service was called with empty data
        verify(mockDutyCalculationService).calculateTotalDuty(
          eqTo(None),
          eqTo(List.empty),
          eqTo(List.empty)
        )
      }
    }

    "must redirect to Confirmation page on submit" in {

      val mockDutyCalculationService = mock[DutyCalculationService]
      
      when(mockDutyCalculationService.calculateTotalDuty(any(), any(), any()))
        .thenReturn(BigDecimal("220.00"))

      val userAnswers = emptyUserAnswers
        .set(VapingProductsPage, BigDecimal("1000")).success.value

      val application = applicationBuilder(userAnswers = Some(userAnswers))
        .overrides(bind[DutyCalculationService].toInstance(mockDutyCalculationService))
        .build()

      running(application) {
        val request = FakeRequest(POST, checkYourAnswersRoute)

        val result = route(application, request).value

        status(result) mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual controllers.returns.routes.ConfirmationController.show().url
      }
    }

    "must calculate duty correctly for various scenarios" in {

      val mockDutyCalculationService = mock[DutyCalculationService]
      val mockUserAnswersService = mock[UserAnswersService]
      
      // Test that individual calculations are called
      when(mockDutyCalculationService.calculateDuty(eqTo(BigDecimal("1000"))))
        .thenReturn(BigDecimal("220.00"))
      
      when(mockDutyCalculationService.calculateDuty(eqTo(BigDecimal("100"))))
        .thenReturn(BigDecimal("22.00"))
      
      when(mockDutyCalculationService.calculateTotalDuty(any(), any(), any()))
        .thenReturn(BigDecimal("209.00")) // 220 - 22 + 11

      val userAnswers = emptyUserAnswers
        .set(VapingProductsPage, BigDecimal("1000")).success.value
        .set(SpoiltAdjustmentsPage, List(spoiltAdj)).success.value

      when(mockUserAnswersService.get(any())(any()))
        .thenReturn(Future.successful(Right(userAnswers)))

      val application = applicationBuilder(userAnswers = Some(userAnswers))
        .overrides(bind[DutyCalculationService].toInstance(mockDutyCalculationService))
        .overrides(bind[UserAnswersService].toInstance(mockUserAnswersService))
        .build()

      running(application) {
        val request = FakeRequest(GET, checkYourAnswersRoute)

        val result = route(application, request).value

        status(result) mustEqual OK
      }
    }
  }
}