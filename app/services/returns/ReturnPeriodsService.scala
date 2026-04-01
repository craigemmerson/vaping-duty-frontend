/*
 * Copyright 2024 HM Revenue & Customs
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

package uk.gov.hmrc.vapingdutyreturns.services.returns

import uk.gov.hmrc.vapingdutyreturns.models.returns.ReturnPeriod

import javax.inject.{Inject, Singleton}
import scala.concurrent.Future

@Singleton
class ReturnPeriodsService @Inject()() {

  private val MOCK_VOLUME_ML = BigDecimal("105000")

  def getPreviousPeriods(year: Int): Future[List[ReturnPeriod]] = {
    // Mock data - returns 9 months for the given year
    val periods = (1 to 9).reverse.map { month =>
      ReturnPeriod(
        year = year,
        month = month,
        volumeDeclared = MOCK_VOLUME_ML
      )
    }.toList
    
    Future.successful(periods)
  }

  def getAvailableYears(): Future[List[Int]] = {
    // Mock data - returns last 3 years
    val currentYear = 2027
    val years = List(currentYear, currentYear - 1, currentYear - 2)
    Future.successful(years)
  }
}