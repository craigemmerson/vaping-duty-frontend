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

package uk.gov.hmrc.vapingdutyreturns.forms.returns

import play.api.data.Form
import play.api.data.Forms._
import play.api.libs.json.{Json, OFormat}

import javax.inject.Singleton

final case class SpoiltAdjustmentFormData(volumeMl: BigDecimal)

object SpoiltAdjustmentFormData {
  implicit val format: OFormat[SpoiltAdjustmentFormData] = Json.format[SpoiltAdjustmentFormData]
}

@Singleton
class SpoiltAdjustmentFormProvider {
  def apply(): Form[SpoiltAdjustmentFormData] = Form(
    "volumeMl" -> bigDecimal
      .verifying("spoiltAdjustment.error.required", _ > 0)
      .transform[SpoiltAdjustmentFormData](SpoiltAdjustmentFormData.apply, _.volumeMl)
  )
}
