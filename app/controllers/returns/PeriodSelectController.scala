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
import pages.returns.PeriodSelectPage
import services.UserAnswersService
import views.html.returns.PeriodSelectView

import java.time.{LocalDate, YearMonth}
import javax.inject.{Inject, Singleton}
import scala.concurrent.{ExecutionContext, Future}
import scala.util.{Failure, Success}

@Singleton
class PeriodSelectController @Inject()(
  val controllerComponents: MessagesControllerComponents,
  identify: ApprovedVapingManufacturerAuthAction,
  userAnswersService: UserAnswersService,
  view: PeriodSelectView
)(implicit ec: ExecutionContext) extends FrontendBaseController with I18nSupport {

  private val MONTHS_TO_SHOW = 12

  def show(year: Option[Int]): Action[AnyContent] = identify.async { implicit request =>
    Future.successful {
      val periods = generatePreviousPeriods()
      Ok(view(periods))
    }
  }

  def submit(year: Int, month: Int, volume: String): Action[AnyContent] = identify.async { implicit request =>
    userAnswersService.get(request.enrolmentVpdId).flatMap {
      case Right(userAnswers) =>
        val volumeDecimal = BigDecimal(volume)
        val period = ReturnPeriod(year, month, volumeDecimal)
        userAnswers.set(PeriodSelectPage, period) match {
          case Success(updatedAnswers) =>
            userAnswersService.set(updatedAnswers).map { _ =>
              Redirect(routes.UnderOverDeclaredController.show())
            }
          case Failure(_) =>
            Future.successful(Redirect(controllers.routes.JourneyRecoveryController.onPageLoad()))
        }
      case Left(_) =>
        Future.successful(Redirect(controllers.routes.JourneyRecoveryController.onPageLoad()))
    }
  }

  private def generatePreviousPeriods(): List[ReturnPeriod] = {
    val currentMonth = YearMonth.from(LocalDate.now())
    
    (1 to MONTHS_TO_SHOW).map { i =>
      val periodMonth = currentMonth.minusMonths(i)
      val volumeDecl = BigDecimal(10000 + (i * 1000))
      
      ReturnPeriod(
        year = periodMonth.getYear,
        month = periodMonth.getMonthValue,
        volumeDeclared = volumeDecl
      )
    }.toList
  }
}
