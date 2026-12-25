import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideHttpClient } from '@angular/common/http';
import { provideAuth } from 'angular-auth-oidc-client';

import { routes } from './app.routes';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes),
    provideHttpClient(),
    provideAuth({
      config: {
        authority: 'https://accounts.google.com',
        redirectUrl: 'http://localhost:4200',
        clientId: 'YOUR_GOOGLE_CLIENT_ID',
        scope: 'openid profile email',
        responseType: 'code',
        silentRenew: true,
        useRefreshToken: true,
        customParamsCodeRequest: {
          client_secret: 'YOUR_GOOGLE_CLIENT_SECRET'
        },
        customParamsAuthRequest: {
          access_type: 'offline',
          prompt: 'consent'
        }
      }
    })
  ]
};
