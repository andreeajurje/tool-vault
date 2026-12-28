import { Component } from '@angular/core';
import { TranslocoDirective } from '@jsverse/transloco';

@Component({
  selector: 'app-page-not-found',
  imports: [TranslocoDirective],
  template: `<p *transloco="let t">{{ t('pageNotFound.message') }}</p>`,
})
export class PageNotFound {}
