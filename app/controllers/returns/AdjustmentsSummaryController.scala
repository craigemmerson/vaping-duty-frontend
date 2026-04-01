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
import pages.returns.UnderOverAdjustmentsPage
import services.UserAnswersService
import views.html.returns.AdjustmentsSummaryView

import javax.inject.{Inject, Singleton}
import scala.concurrent.{ExecutionContext, Future}
import scala.util.{Failure, Success}

@Singleton
class AdjustmentsSummaryController @Inject()(
  val controllerComponents: MessagesControllerComponents,
  identify: ApprovedVapingManufacturerAuthAction,
  userAnswersService: UserAnswersService,
  view: AdjustmentsSummaryView
)(implicit ec: ExecutionContext) extends FrontendBaseController with I18nSupport {

  def show(): Action[AnyContent] = identify.async { implicit request =>
    userAnswersService.get(request.enrolmentVpdId).map {
      case Right(userAnswers) =>
        val adjustments = userAnswers.get(UnderOverAdjustmentsPage).getOrElse(List.empty)
        Ok(view(adjustments))
      case Left(_) =>
        Redirect(controllers.routes.JourneyRecoveryController.onPageLoad())
    }
  }

  def submit(): Action[AnyContent] = Action { implicit request =>
    Redirect(routes.AdjustmentReasonController.show())
  }

  def remove(index: Int): Action[AnyContent] = identify.async { implicit request =>
    userAnswersService.get(request.enrolmentVpdId).flatMap {
      case Right(userAnswers) =>
        val adjustments = userAnswers.get(UnderOverAdjustmentsPage).getOrElse(List.empty)
        
        if (index >= 0 && index < adjustments.size) {
          val updatedAdjustments = adjustments.zipWithIndex.filterNot(_._2 == index).map(_._1)
          userAnswers.set(UnderOverAdjustmentsPage, updatedAdjustments) match {
            case Success(updatedAnswers) =>
              userAnswersService.set(updatedAnswers).map { _ =>
                Redirect(routes.AdjustmentsSummaryController.show())
              }
            case Failure(_) =>
              Future.successful(Redirect(controllers.routes.JourneyRecoveryController.onPageLoad()))
          }
        } else {
          Future.successful(Redirect(routes.AdjustmentsSummaryController.show()))
        }
      case Left(_) =>
        Future.successful(Redirect(controllers.routes.JourneyRecoveryController.onPageLoad()))
    }
  }
}