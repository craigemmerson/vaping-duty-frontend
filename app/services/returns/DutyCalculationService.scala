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

import config.FrontendAppConfig
import uk.gov.hmrc.vapingdutyreturns.models.returns.{AdjustmentType, SpoiltAdjustment, UnderOverAdjustment}
import uk.gov.hmrc.vapingdutyreturns.models.returns.AdjustmentType._

import javax.inject.{Inject, Singleton}

@Singleton
class DutyCalculationService @Inject()(appConfig: FrontendAppConfig) {

  /**
   * Calculate duty for a volume in millilitres
   * Duty rate is per 10ml, so divide volume by 10 and multiply by rate
   */
  def calculateDuty(volumeMl: BigDecimal): BigDecimal = {
    (volumeMl / 10) * appConfig.dutyRatePer10ml
  }

  /**
   * Calculate total duty for the entire return
   * @param dutyDeclaration Volume of vaping products declared (if any)
   * @param spoiltAdjustments List of spoilt product adjustments (reduces duty)
   * @param underOverAdjustments List of under/over declaration adjustments
   * @return Total duty amount (can be negative if adjustments exceed declaration)
   */
  def calculateTotalDuty(
    dutyDeclaration: Option[BigDecimal],
    spoiltAdjustments: List[SpoiltAdjustment],
    underOverAdjustments: List[UnderOverAdjustment]
  ): BigDecimal = {
    
    // Base duty from current declaration
    val baseDuty = dutyDeclaration.map(calculateDuty).getOrElse(BigDecimal(0))
    
    // Spoilt adjustments reduce duty
    val spoiltAdjustment = spoiltAdjustments.map(adj => calculateDuty(adj.volumeMl)).sum
    
    // Under-declared increases duty, over-declared decreases duty
    val underDeclaredAdjustment = underOverAdjustments
      .filter(_.adjustmentType == UnderDeclared)
      .map(adj => calculateDuty(adj.volumeMl))
      .sum
    
    val overDeclaredAdjustment = underOverAdjustments
      .filter(_.adjustmentType != UnderDeclared)
      .map(adj => calculateDuty(adj.volumeMl))
      .sum
    
    // Total: base + under - spoilt - over
    baseDuty + underDeclaredAdjustment - spoiltAdjustment - overDeclaredAdjustment
  }
}