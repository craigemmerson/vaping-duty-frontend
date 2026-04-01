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

package controllers.returns

import play.api.i18n.I18nSupport
import play.api.mvc.{Action, AnyContent, MessagesControllerComponents}
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController
import forms.returns.YesNoFormProvider
import services.UserAnswersService
import views.html.returns.AdditionalAdjustmentsView

import javax.inject.{Inject, Singleton}
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class AdditionalAdjustmentsController @Inject()(
  val controllerComponents: MessagesControllerComponents,
  userAnswersService: UserAnswersService,
  formProvider: YesNoFormProvider,
  view: AdditionalAdjustmentsView
)(implicit ec: ExecutionContext) extends FrontendBaseController with I18nSupport {

  private val form = formProvider("additionalAdjustments.error.required")

  def show(): Action[AnyContent] = Action.async { implicit request =>
    Future.successful(Ok(view(form)))
  }

  def submit(): Action[AnyContent] = Action.async { implicit request =>
    form.bindFromRequest().fold(
      formWithErrors => Future.successful(BadRequest(view(formWithErrors))),
      value => {
        if (value.value) {
          Future.successful(Redirect(routes.PeriodSelectController.show(None)))
        } else {
          Future.successful(Redirect(routes.AdjustmentsSummaryController.show()))
        }
      }
    )
  }
}