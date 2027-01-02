import {
  ChangeDetectorRef,
  Component,
  Directive,
  ElementRef,
  Input,
  inject,
  signal
} from '@angular/core';

import { FormsModule } from '@angular/forms';
import { MarkdownComponent } from 'ngx-markdown';

import {
  createElement,
  Sparkles,
  Users,
  Building2,
  Plus,
  MessageSquare,
  ArrowUp,
  ArrowUpRight,
  Menu,
  Search,
  CalendarDays,
  BookOpen,
  Trash2,
  PanelsTopLeft
} from 'lucide';

const icons = {
  Sparkles,
  Users,
  Building2,
  Plus,
  MessageSquare,
  ArrowUp,
  ArrowUpRight,
  Menu,
  Search,
  CalendarDays,
  BookOpen,
  Trash2,
  PanelsTopLeft
};

type Icon = keyof typeof icons;

@Directive({
  selector: '[icon]'
})
class SymbolIcon {

  private el = inject(ElementRef);

  @Input() set icon(name: Icon) {
    this.el.nativeElement.replaceChildren(
        createElement(icons[name])
    );
  }
}

interface Thread {
  id?: string;
  messages: {
    question: string;
    answer?: string;
    failed?: boolean;
  }[];
}

interface Employee {
  firstName: string;
  lastName: string;
  email: string;
  position: string;
  departmentName: string;
}

interface Department {
  name: string;
  description: string;
}

@Component({
  selector: 'hr-app',
  imports: [
    FormsModule,
    SymbolIcon,
    MarkdownComponent
  ],
  templateUrl: './app.html'
})
export class App {

  pages = [
    'Assistant IA',
    'Collaborateurs',
    'Départements'
  ];

  symbols: Icon[] = [
    'Sparkles',
    'Users',
    'Building2'
  ];

  ideas: [Icon, string, string][] = [
    [
      'CalendarDays',
      'Congés',
      'Comment poser des congés ?'
    ],
    [
      'Users',
      'Équipes',
      'Qui travaille au département IT ?'
    ],
    [
      'BookOpen',
      'Politique RH',
      'Quelles sont les règles du télétravail ?'
    ]
  ];

  page = signal(0);
  menu = false;

  threads: Thread[] = [];

  active = signal<Thread>({
    messages: []
  });

  draft = '';
  search = '';

  employees = signal<Employee[]>([]);
  departments = signal<Department[]>([]);
  status = signal('');

  private request = 0;
  private change = inject(ChangeDetectorRef);

  // Navigation et chargement des données

  async open(index: number) {

    this.menu = false;
    this.page.set(index);
    this.search = '';

    const token = ++this.request;

    if (!index) return;

    this.status.set('Chargement…');

    try {

      const res = await fetch(
          index === 1
              ? '/api/employees'
              : '/api/departments'
      );

      if (!res.ok) throw Error();

      const data = await res.json();

      if (token !== this.request) return;

      if (!Array.isArray(data)) throw Error();

      if (index === 1) {
        this.employees.set(data);
      } else {
        this.departments.set(data);
      }

      this.status.set('');

    } catch {

      if (token === this.request) {
        this.status.set(
            'Annuaire indisponible. Vérifiez le service RH sur le port 9090.'
        );
      }
    }
  }

  // Recherche

  matches(...values: string[]) {

    return values
        .join(' ')
        .toLowerCase()
        .includes(
            this.search.trim().toLowerCase()
        );
  }

  // Gestion des conversations

  select(thread: Thread = { messages: [] }) {

    this.open(0);
    this.active.set(thread);
    this.draft = '';
    this.scroll();
  }

  remove(thread: Thread) {

    this.threads = this.threads.filter(
        t => t !== thread
    );

    if (this.active() === thread) {
      this.select();
    }
  }

  // Défilement automatique

  private scroll() {

    requestAnimationFrame(() =>
        document
            .querySelector('.end')
            ?.scrollIntoView()
    );
  }

  // Vérification du chargement

  get pending() {

    const last = this.active().messages.at(-1);

    return last && !last.answer && !last.failed;
  }

  // Envoi des messages à SmartHR AI

  async send(value = this.draft) {

    const question = value.trim();

    if (!question || this.pending) return;

    const thread = this.active();

    if (!thread.messages.length) {
      this.threads.unshift(thread);
    }

    this.draft = '';

    const item: Thread['messages'][number] = {
      question
    };

    thread.messages.push(item);

    this.scroll();

    try {

      const res = await fetch('/api/chat', {

        method: 'POST',

        headers: {
          'Content-Type': 'application/json'
        },

        body: JSON.stringify({
          message: question,
          conversationId: thread.id
        }),

        signal: AbortSignal.timeout(90000)
      });

      if (!res.ok) throw Error();

      const data = await res.json();

      if (!data.response || !data.conversationId) {
        throw Error();
      }

      thread.id = data.conversationId;

      item.answer = data.response;

    } catch {

      item.failed = true;
    }

    if (this.active() === thread) {
      this.scroll();
    }

    this.change.markForCheck();
  }

  // Filtrage des employés

  get filteredEmployees() {

    return this.employees().filter(e =>
        this.matches(
            e.firstName,
            e.lastName,
            e.position,
            e.departmentName,
            e.email
        )
    );
  }

  // Filtrage des départements

  get filteredDepartments() {

    return this.departments().filter(d =>
        this.matches(
            d.name,
            d.description
        )
    );
  }
}