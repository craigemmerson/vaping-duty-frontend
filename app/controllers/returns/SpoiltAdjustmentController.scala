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

import controllers.actions.ApprovedVapingManufacturerAuthAction
import play.api.i18n.I18nSupport
import play.api.mvc.{Action, AnyContent, MessagesControllerComponents}
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController
import uk.gov.hmrc.vapingdutyreturns.forms.returns.SpoiltAdjustmentFormProvider
import uk.gov.hmrc.vapingdutyreturns.models.returns.SpoiltAdjustment
import pages.returns.{SelectedPeriodPage, SpoiltAdjustmentsPage}
import services.UserAnswersService
import views.html.returns.SpoiltAdjustmentView

import javax.inject.{Inject, Singleton}
import scala.concurrent.{ExecutionContext, Future}
import scala.util.{Failure, Success}

@Singleton
class SpoiltAdjustmentController @Inject()(
  val controllerComponents: MessagesControllerComponents,
  identify: ApprovedVapingManufacturerAuthAction,
  userAnswersService: UserAnswersService,
  formProvider: SpoiltAdjustmentFormProvider,
  view: SpoiltAdjustmentView
)(implicit ec: ExecutionContext) extends FrontendBaseController with I18nSupport {

  private val form = formProvider()

  def show(): Action[AnyContent] = identify.async { implicit request =>
    userAnswersService.get(request.enrolmentVpdId).map {
      case Right(userAnswers) =>
        userAnswers.get(SelectedPeriodPage) match {
          case Some(period) =>
            Ok(view(form, period))
          case None =>
            // If no period selected, redirect back to period selection
            Redirect(routes.PeriodSelectSpoiltController.show())
        }
      case Left(_) =>
        Redirect(controllers.routes.JourneyRecoveryController.onPageLoad())
    }
  }

  def submit(): Action[AnyContent] = identify.async { implicit request =>
    userAnswersService.get(request.enrolmentVpdId).flatMap {
      case Right(userAnswers) =>
        userAnswers.get(SelectedPeriodPage) match {
          case Some(period) =>
            form.bindFromRequest().fold(
              formWithErrors =>
                Future.successful(BadRequest(view(formWithErrors, period))),
              formData => {
                val newAdjustment = SpoiltAdjustment(
                  period = period,
                  volumeMl = formData.volumeMl
                )
                
                val existingAdjustments = userAnswers.get(SpoiltAdjustmentsPage).getOrElse(List.empty)
                val updatedAdjustments = existingAdjustments :+ newAdjustment
                
                userAnswers.set(SpoiltAdjustmentsPage, updatedAdjustments) match {
                  case Success(updatedAnswers) =>
                    userAnswersService.set(updatedAnswers).map { _ =>
                      Redirect(routes.AdditionalAdjustmentsSpoiltController.show())
                    }
                  case Failure(_) =>
                    Future.successful(Redirect(controllers.routes.JourneyRecoveryController.onPageLoad()))
                }
              }
            )
          case None =>
            Future.successful(Redirect(routes.PeriodSelectSpoiltController.show()))
        }
      case Left(_) =>
        Future.successful(Redirect(controllers.routes.JourneyRecoveryController.onPageLoad()))
    }
  }
}