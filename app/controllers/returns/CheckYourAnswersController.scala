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

import controllers.actions.ApprovedVapingManufacturerAuthAction
import pages.returns.VapingProductsPage
import pages.returns._
import play.api.i18n.{I18nSupport, MessagesApi}
import play.api.mvc.{Action, AnyContent, MessagesControllerComponents}
import services.UserAnswersService
import services.returns.DutyCalculationService
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController
import uk.gov.hmrc.vapingdutyreturns.models.returns.ReturnSummary
import views.html.returns.CheckYourAnswersView

import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}

class CheckYourAnswersController @Inject()(
  override val messagesApi: MessagesApi,
  identify: ApprovedVapingManufacturerAuthAction,
  val controllerComponents: MessagesControllerComponents,
  userAnswersService: UserAnswersService,
  dutyCalculationService: DutyCalculationService,
  view: CheckYourAnswersView
)(implicit ec: ExecutionContext) extends FrontendBaseController with I18nSupport {

  def show(): Action[AnyContent] = identify.async { implicit request =>
    userAnswersService.get(request.enrolmentVpdId).map {
      case Right(userAnswers) =>
        // Extract all data from UserAnswers
        val dutyDeclaration = userAnswers.get(VapingProductsPage)
        val spoiltAdjustments = userAnswers.get(SpoiltAdjustmentsPage).getOrElse(List.empty)
        val underOverAdjustments = userAnswers.get(UnderOverAdjustmentsPage).getOrElse(List.empty)
        val adjustmentReason = userAnswers.get(AdjustmentReasonPage)
        val dutySuspense = userAnswers.get(DutySuspensePage)
        
        // Calculate total duty
        val totalDuty = dutyCalculationService.calculateTotalDuty(
          dutyDeclaration,
          spoiltAdjustments,
          underOverAdjustments
        )
        
        // Build summary
        val summary = ReturnSummary(
          dutyDeclaration = dutyDeclaration,
          spoiltAdjustments = spoiltAdjustments,
          underOverAdjustments = underOverAdjustments,
          adjustmentReason = adjustmentReason,
          dutySuspense = dutySuspense,
          totalDuty = totalDuty
        )
        
        Ok(view(summary, dutyCalculationService))
      case Left(_) =>
        Redirect(controllers.routes.JourneyRecoveryController.onPageLoad())
    }
  }

  def submit(): Action[AnyContent] = identify.async { implicit request =>
    // TODO: Submit to backend service
    // For now, just redirect to confirmation page
    Future.successful(Redirect(routes.ConfirmationController.show()))
  }
}