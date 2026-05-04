import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';
import { environment } from '../../../../environments/environment';

@Component({
  selector: 'app-footer',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './footer.component.html',
})
export class FooterComponent {
  readonly currentYear = new Date().getFullYear();
  readonly appVersion = environment.appConfig.APP_VERSION;
  readonly supportPhone = environment.appConfig.SUPPORT_PHONE;
  readonly supportEmail = environment.appConfig.SUPPORT_EMAIL;
}
