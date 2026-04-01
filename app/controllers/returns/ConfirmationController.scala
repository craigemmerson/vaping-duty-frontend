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
import views.html.returns.ConfirmationView

import javax.inject.Inject
import scala.concurrent.ExecutionContext
import scala.util.Random

class ConfirmationController @Inject()(
  override val messagesApi: MessagesApi,
  identify: ApprovedVapingManufacturerAuthAction,
  val controllerComponents: MessagesControllerComponents,
  userAnswersService: UserAnswersService,
  dutyCalculationService: DutyCalculationService,
  view: ConfirmationView
)(implicit ec: ExecutionContext) extends FrontendBaseController with I18nSupport {

  private val REFERENCE_PREFIX = "VPD"
  private val REFERENCE_LENGTH = 11

  def show(): Action[AnyContent] = identify.async { implicit request =>
    userAnswersService.get(request.enrolmentVpdId).map {
      case Right(userAnswers) =>
        // Extract data needed for calculations
        val dutyDeclaration = userAnswers.get(VapingProductsPage)
        val spoiltAdjustments = userAnswers.get(SpoiltAdjustmentsPage).getOrElse(List.empty)
        val underOverAdjustments = userAnswers.get(UnderOverAdjustmentsPage).getOrElse(List.empty)
        
        // Calculate total duty
        val totalDuty = dutyCalculationService.calculateTotalDuty(
          dutyDeclaration,
          spoiltAdjustments,
          underOverAdjustments
        )
        
        // Generate reference number
        val referenceNumber = generateReferenceNumber()
        
        Ok(view(referenceNumber, totalDuty))
      case Left(_) =>
        Redirect(controllers.routes.JourneyRecoveryController.onPageLoad())
    }
  }

  private def generateReferenceNumber(): String = {
    val randomDigits = Random.alphanumeric
      .filter(_.isDigit)
      .take(REFERENCE_LENGTH)
      .mkString
    
    s"$REFERENCE_PREFIX$randomDigits"
  }
}