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

final case class UnderOverDeclaredFormData(
  adjustmentType: String,
  volume: Option[BigDecimal]
)

object UnderOverDeclaredFormData {
  implicit val format: OFormat[UnderOverDeclaredFormData] = Json.format[UnderOverDeclaredFormData]
}

@Singleton
class UnderOverDeclaredFormProvider {
  
  private val UNDER_DECLARED = "underDeclared"
  private val OVER_DECLARED = "overDeclared"

  def apply(): Form[UnderOverDeclaredFormData] = Form(
    mapping(
      "adjustmentType" -> text
        .verifying("underOverDeclared.error.required", _.nonEmpty),
      "volume" -> optional(bigDecimal)
    )(UnderOverDeclaredFormData.apply)(d => Some((d.adjustmentType, d.volume)))
      .verifying("underOverDeclared.error.volumeRequired", data =>
        data.adjustmentType.isEmpty || data.volume.exists(_ > 0)
      )
  )
}
