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

package pages.returns

import play.api.libs.json.JsPath
import uk.gov.hmrc.vapingdutyreturns.models.returns.SpoiltAdjustment
import pages.QuestionPage

case object SpoiltAdjustmentsPage extends QuestionPage[List[SpoiltAdjustment]] {
  override def path: JsPath = JsPath \ "returns" \ "spoiltAdjustments"
  override def toString: String = "spoiltAdjustments"
}