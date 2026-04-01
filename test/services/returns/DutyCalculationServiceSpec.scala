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

package services.returns

import base.SpecBase
import config.FrontendAppConfig
import org.mockito.Mockito.when
import org.scalatestplus.mockito.MockitoSugar
import uk.gov.hmrc.vapingdutyreturns.models.returns._

class DutyCalculationServiceSpec extends SpecBase with MockitoSugar {

  val appConfig: FrontendAppConfig = mock[FrontendAppConfig]
  
  // Assuming duty rate is £2.20 per 10ml
  val DUTY_RATE = BigDecimal("2.20")
  
  when(appConfig.dutyRatePer10ml).thenReturn(DUTY_RATE)
  
  val service = new DutyCalculationService(appConfig)

  "DutyCalculationService" - {

    "calculateDuty" - {

      "must calculate duty correctly for a given volume" in {
        val volume = BigDecimal("1000") // 1000ml
        val expectedDuty = BigDecimal("220.00") // (1000 / 10) * 2.20 = 220

        val result = service.calculateDuty(volume)

        result mustEqual expectedDuty
      }

      "must calculate duty correctly for small volumes" in {
        val volume = BigDecimal("10") // 10ml
        val expectedDuty = BigDecimal("2.20") // (10 / 10) * 2.20 = 2.20

        val result = service.calculateDuty(volume)

        result mustEqual expectedDuty
      }

      "must calculate duty correctly for fractional volumes" in {
        val volume = BigDecimal("5.5") // 5.5ml
        val expectedDuty = BigDecimal("1.21") // (5.5 / 10) * 2.20 = 1.21

        val result = service.calculateDuty(volume)

        result mustEqual expectedDuty
      }

      "must return zero duty for zero volume" in {
        val volume = BigDecimal("0")
        val expectedDuty = BigDecimal("0")

        val result = service.calculateDuty(volume)

        result mustEqual expectedDuty
      }
    }

    "calculateTotalDuty" - {

      val period = ReturnPeriod(2026, 10, BigDecimal("1000"))

      "must calculate total duty with only declaration" in {
        val declaration = Some(BigDecimal("1000"))
        val expectedDuty = BigDecimal("220.00")

        val result = service.calculateTotalDuty(declaration, List.empty, List.empty)

        result mustEqual expectedDuty
      }

      "must calculate total duty with declaration and spoilt adjustments" in {
        val declaration = Some(BigDecimal("1000"))
        val spoiltAdj = SpoiltAdjustment(period, BigDecimal("100"))
        // Base: 220, Spoilt: -22, Total: 198
        val expectedDuty = BigDecimal("198.00")

        val result = service.calculateTotalDuty(declaration, List(spoiltAdj), List.empty)

        result mustEqual expectedDuty
      }

      "must calculate total duty with declaration and under-declared adjustments" in {
        val declaration = Some(BigDecimal("1000"))
        val underAdj = UnderOverAdjustment(period, AdjustmentType.UnderDeclared, BigDecimal("50"))
        // Base: 220, Under: +11, Total: 231
        val expectedDuty = BigDecimal("231.00")

        val result = service.calculateTotalDuty(declaration, List.empty, List(underAdj))

        result mustEqual expectedDuty
      }

      "must calculate total duty with declaration and over-declared adjustments" in {
        val declaration = Some(BigDecimal("1000"))
        val overAdj = UnderOverAdjustment(period, AdjustmentType.OverDeclared, BigDecimal("50"))
        // Base: 220, Over: -11, Total: 209
        val expectedDuty = BigDecimal("209.00")

        val result = service.calculateTotalDuty(declaration, List.empty, List(overAdj))

        result mustEqual expectedDuty
      }

      "must calculate total duty with all adjustment types" in {
        val declaration = Some(BigDecimal("1000"))
        val spoiltAdj = SpoiltAdjustment(period, BigDecimal("100"))
        val underAdj = UnderOverAdjustment(period, AdjustmentType.UnderDeclared, BigDecimal("50"))
        val overAdj = UnderOverAdjustment(period, AdjustmentType.OverDeclared, BigDecimal("25"))
        
        // Base: 220
        // Spoilt: -22
        // Under: +11
        // Over: -5.5
        // Total: 203.5
        val expectedDuty = BigDecimal("203.50")

        val result = service.calculateTotalDuty(
          declaration, 
          List(spoiltAdj), 
          List(underAdj, overAdj)
        )

        result mustEqual expectedDuty
      }

      "must calculate total duty with multiple adjustments of same type" in {
        val declaration = Some(BigDecimal("1000"))
        val spoiltAdj1 = SpoiltAdjustment(period, BigDecimal("100"))
        val spoiltAdj2 = SpoiltAdjustment(period, BigDecimal("50"))
        
        // Base: 220
        // Spoilt1: -22
        // Spoilt2: -11
        // Total: 187
        val expectedDuty = BigDecimal("187.00")

        val result = service.calculateTotalDuty(
          declaration, 
          List(spoiltAdj1, spoiltAdj2), 
          List.empty
        )

        result mustEqual expectedDuty
      }

      "must return zero when there is no declaration and no adjustments" in {
        val result = service.calculateTotalDuty(None, List.empty, List.empty)

        result mustEqual BigDecimal("0")
      }

      "must handle negative total duty when adjustments exceed declaration" in {
        val declaration = Some(BigDecimal("100"))
        val spoiltAdj = SpoiltAdjustment(period, BigDecimal("200"))
        
        // Base: 22
        // Spoilt: -44
        // Total: -22 (refund scenario)
        val expectedDuty = BigDecimal("-22.00")

        val result = service.calculateTotalDuty(declaration, List(spoiltAdj), List.empty)

        result mustEqual expectedDuty
      }
    }
  }
}