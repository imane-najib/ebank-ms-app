import { Routes } from '@angular/router';
import {Accounts} from './accounts/accounts';
import { BotUi } from './bot-ui/bot-ui';
import { CreditRequestComponent } from './credits/client/credit-request/credit-request';
import { MyCreditsComponent } from './credits/client/my-credits/my-credits';

import { CreditRequestsComponent } from './credits/advisor/credit-requests/credit-requests';
import { CreditDashboardComponent } from './credits/advisor/credit-dashboard/credit-dashboard';
import { TelegramLinkComponent } from './telegram-link/telegram-link';
import { NotificationListComponent } from './notifications/components/notification-list/notification-list';

export const routes: Routes = [
  { path: 'accounts', component: Accounts },
  { path: 'bot', component: BotUi },
  { path: 'credits/new', component: CreditRequestComponent },
  { path: 'credits/my-requests', component: MyCreditsComponent },
  { path: 'advisor/credits', component: CreditRequestsComponent },
  { path: 'advisor/dashboard', component: CreditDashboardComponent },
  { path: 'notifications', component: NotificationListComponent },
  { path: 'telegram-link', component: TelegramLinkComponent},
  {
    path: '',
    redirectTo: 'accounts',
    pathMatch: 'full',
  },
];
