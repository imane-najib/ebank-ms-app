import {
  APP_INITIALIZER,
  ApplicationConfig,
  importProvidersFrom,
  provideBrowserGlobalErrorListeners
} from '@angular/core';

import { provideRouter } from '@angular/router';

import { routes } from './app.routes';

import { provideMarkdown } from 'ngx-markdown';

import {
  HTTP_INTERCEPTORS,
  provideHttpClient,
  withInterceptors,
  withInterceptorsFromDi
} from '@angular/common/http';

import {
  KeycloakAngularModule,
  KeycloakService,
  KeycloakBearerInterceptor
} from 'keycloak-angular';

import { loadingInterceptorInterceptor }
  from './interceptors/loading-interceptor-interceptor';

function initializeKeycloak(
  keycloak: KeycloakService
) {

  return () =>

    keycloak.init({

      config: {
        url: 'http://localhost:8080',
        realm: 'ebank-realm',
        clientId: 'ebank-client-ang'
      },

      initOptions: {

        onLoad: 'check-sso',

        silentCheckSsoRedirectUri:
          window.location.origin + '/silent-check-sso.html',

        checkLoginIframe: false

      }

    });
}

export const appConfig: ApplicationConfig = {

  providers: [

    provideBrowserGlobalErrorListeners(),

    provideRouter(routes),

    provideMarkdown(),

    importProvidersFrom(KeycloakAngularModule),

    {
      provide: APP_INITIALIZER,
      useFactory: initializeKeycloak,
      multi: true,
      deps: [KeycloakService]
    },

    {
      provide: HTTP_INTERCEPTORS,
      useClass: KeycloakBearerInterceptor,
      multi: true
    },

    provideHttpClient(
      withInterceptors([
        loadingInterceptorInterceptor
      ]),
      withInterceptorsFromDi()
    )

  ]

};
