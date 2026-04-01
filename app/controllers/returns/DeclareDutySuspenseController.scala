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
import forms.returns.YesNoFormProvider
import forms.returns.YesNoAnswer
import pages.returns.DeclareDutySuspensePage
import services.UserAnswersService
import views.html.returns.DeclareDutySuspenseView

import javax.inject.{Inject, Singleton}
import scala.concurrent.{ExecutionContext, Future}
import scala.util.{Failure, Success}

@Singleton
class DeclareDutySuspenseController @Inject()(
  val controllerComponents: MessagesControllerComponents,
  identify: ApprovedVapingManufacturerAuthAction,
  userAnswersService: UserAnswersService,
  formProvider: YesNoFormProvider,
  view: DeclareDutySuspenseView
)(implicit ec: ExecutionContext) extends FrontendBaseController with I18nSupport {

  private val form = formProvider("declareDutySuspense.error.required")

  def show(): Action[AnyContent] = identify.async { implicit request =>
    userAnswersService.get(request.enrolmentVpdId).flatMap {
      case Right(userAnswers) =>
        val preparedForm = userAnswers.get(DeclareDutySuspensePage) match {
          case Some(value) => form.fill(YesNoAnswer(value))
          case None => form
        }
        Future.successful(Ok(view(preparedForm)))
      case Left(_) =>
        // User answers don't exist yet, create them
        val userDetails = models.UserDetails(request.enrolmentVpdId, request.userId)
        userAnswersService.createUserAnswers(userDetails).map {
          case Right(newUserAnswers) =>
            Ok(view(form))
          case Left(_) =>
            Redirect(controllers.routes.JourneyRecoveryController.onPageLoad())
        }
    }
  }

  def submit(): Action[AnyContent] = identify.async { implicit request =>
    form.bindFromRequest().fold(
      formWithErrors => Future.successful(BadRequest(view(formWithErrors))),
      value =>
        userAnswersService.get(request.enrolmentVpdId).flatMap {
          case Right(userAnswers) =>
            userAnswers.set(DeclareDutySuspensePage, value.value) match {
              case Success(updatedAnswers) =>
                userAnswersService.set(updatedAnswers).map { _ =>
                  if (value.value) {
                    Redirect(routes.DutySuspenseController.show())
                  } else {
                    Redirect(routes.TaskListController.show())
                  }
                }
              case Failure(_) =>
                Future.successful(Redirect(controllers.routes.JourneyRecoveryController.onPageLoad()))
            }
          case Left(_) =>
            Future.successful(Redirect(controllers.routes.JourneyRecoveryController.onPageLoad()))
        }
    )
  }
}