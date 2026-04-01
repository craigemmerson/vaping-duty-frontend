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
import forms.returns.YesNoFormProvider
import forms.returns.YesNoAnswer
import pages.returns.DeclareQuestionPage
import play.api.i18n.{I18nSupport, MessagesApi}
import play.api.mvc.{Action, AnyContent, MessagesControllerComponents}
import services.UserAnswersService
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController
import views.html.returns.DeclareQuestionView

import javax.inject.Inject
import play.api.Logging
import scala.concurrent.{ExecutionContext, Future}
import scala.util.{Failure, Success}

class DeclareQuestionController @Inject()(
  override val messagesApi: MessagesApi,
  identify: ApprovedVapingManufacturerAuthAction,
  val controllerComponents: MessagesControllerComponents,
  userAnswersService: UserAnswersService,
  formProvider: YesNoFormProvider,
  view: DeclareQuestionView
)(implicit ec: ExecutionContext) extends FrontendBaseController with I18nSupport with Logging {

  private val form = formProvider("returns.declareQuestion.error.required")

  def show(): Action[AnyContent] = identify.async { implicit request =>
    userAnswersService.get(request.enrolmentVpdId).flatMap {
      case Right(userAnswers) =>
        val preparedForm = userAnswers.get(DeclareQuestionPage) match {
          case Some(value) => form.fill(YesNoAnswer(value))
          case None => form
        }
        Future.successful(Ok(view(preparedForm)))
      case Left(error) =>
        // User answers don't exist yet, create them
        logger.warn(s"User answers not found for VPD ID: ${request.enrolmentVpdId}, error: $error. Attempting to create...")
        val userDetails = models.UserDetails(request.enrolmentVpdId, request.userId)
        userAnswersService.createUserAnswers(userDetails).map {
          case Right(newUserAnswers) =>
            logger.info(s"Successfully created user answers for VPD ID: ${request.enrolmentVpdId}")
            Ok(view(form))
          case Left(createError) =>
            logger.error(s"Failed to create user answers for VPD ID: ${request.enrolmentVpdId}, error: $createError")
            Redirect(controllers.routes.JourneyRecoveryController.onPageLoad())
        }
    }
  }

  def submit(): Action[AnyContent] = identify.async { implicit request =>
    form.bindFromRequest().fold(
      formWithErrors =>
        Future.successful(BadRequest(view(formWithErrors))),
      answer =>
        userAnswersService.get(request.enrolmentVpdId).flatMap {
          case Right(userAnswers) =>
            userAnswers.set(DeclareQuestionPage, answer.value) match {
              case Success(updatedAnswers) =>
                userAnswersService.set(updatedAnswers).map { _ =>
                  if (answer.value) {
                    Redirect(routes.VapingProductsController.show())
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