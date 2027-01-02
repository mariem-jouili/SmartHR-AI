import { bootstrapApplication } from '@angular/platform-browser';
import { provideMarkdown } from 'ngx-markdown';
import { App } from './app/app';

bootstrapApplication(App, {
    providers: [
        provideMarkdown()
    ]
}).catch(console.error);