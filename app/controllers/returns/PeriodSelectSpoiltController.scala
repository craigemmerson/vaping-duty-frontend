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
import uk.gov.hmrc.vapingdutyreturns.models.returns.ReturnPeriod
import pages.returns.SelectedPeriodPage
import uk.gov.hmrc.vapingdutyreturns.services.returns.ReturnPeriodsService
import services.UserAnswersService
import views.html.returns.PeriodSelectSpoiltView

import javax.inject.{Inject, Singleton}
import scala.concurrent.{ExecutionContext, Future}
import scala.util.{Failure, Success}

@Singleton
class PeriodSelectSpoiltController @Inject()(
  val controllerComponents: MessagesControllerComponents,
  identify: ApprovedVapingManufacturerAuthAction,
  userAnswersService: UserAnswersService,
  returnPeriodsService: ReturnPeriodsService,
  view: PeriodSelectSpoiltView
)(implicit ec: ExecutionContext) extends FrontendBaseController with I18nSupport {

  def show(year: Option[Int] = None): Action[AnyContent] = identify.async { implicit request =>
    val selectedYear = year.getOrElse(2027) // Default to 2027 if no year provided
    
    for {
      periods <- returnPeriodsService.getPreviousPeriods(selectedYear)
      years <- returnPeriodsService.getAvailableYears()
    } yield Ok(view(periods, years, selectedYear))
  }

  def submit(year: Int, month: Int, volume: String): Action[AnyContent] = identify.async { implicit request =>
    val period = ReturnPeriod(
      year = year,
      month = month,
      volumeDeclared = BigDecimal(volume)
    )
    
    userAnswersService.get(request.enrolmentVpdId).flatMap {
      case Right(userAnswers) =>
        userAnswers.set(SelectedPeriodPage, period) match {
          case Success(updatedAnswers) =>
            userAnswersService.set(updatedAnswers).map { _ =>
              Redirect(routes.SpoiltAdjustmentController.show())
            }
          case Failure(_) =>
            Future.successful(Redirect(controllers.routes.JourneyRecoveryController.onPageLoad()))
        }
      case Left(_) =>
        Future.successful(Redirect(controllers.routes.JourneyRecoveryController.onPageLoad()))
    }
  }
}