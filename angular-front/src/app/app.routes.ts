import { Routes } from '@angular/router';

import { Accounts } from './accounts/accounts';

import { BotUi } from './bot-ui/bot-ui';

import { CreditRequestComponent } from './credits/client/credit-request/credit-request';

import { MyCreditsComponent } from './credits/client/my-credits/my-credits';

import { CreditRequestsComponent } from './credits/advisor/credit-requests/credit-requests';

import { CreditDashboardComponent } from './credits/advisor/credit-dashboard/credit-dashboard';

import { TelegramLinkComponent } from './telegram-link/telegram-link';

import { NotificationListComponent } from './notifications/components/notification-list/notification-list';

import { AuthGuard } from './guards/auth-guard';

export const routes: Routes = [
  {
    path: 'accounts',
    component: Accounts,
    canActivate: [AuthGuard],
    data: { roles: ['CLIENT', 'ADVISOR', 'ADMIN'] },
  },

  {
    path: 'bot',
    component: BotUi,
    canActivate: [AuthGuard],
    data: { roles: ['CLIENT'] },
  },

  {
    path: 'credits/new',
    component: CreditRequestComponent,
    canActivate: [AuthGuard],
    data: { roles: ['CLIENT'] },
  },

  {
    path: 'credits/my-requests',
    component: MyCreditsComponent,
    canActivate: [AuthGuard],
    data: { roles: ['CLIENT'] },
  },

  {
    path: 'advisor/credits',
    component: CreditRequestsComponent,
    canActivate: [AuthGuard],
    data: { roles: ['ADVISOR'] },
  },

  {
    path: 'advisor/dashboard',
    component: CreditDashboardComponent,
    canActivate: [AuthGuard],
    data: { roles: ['ADVISOR'] },
  },

  {
    path: 'notifications',
    component: NotificationListComponent,
    canActivate: [AuthGuard],
    data: { roles: ['CLIENT'] },
  },

  {
    path: 'telegram-link',
    component: TelegramLinkComponent,
    canActivate: [AuthGuard],
    data: { roles: ['CLIENT'] },
  },

  {
    path: '',
    redirectTo: 'accounts',
    pathMatch: 'full',
  },
];
