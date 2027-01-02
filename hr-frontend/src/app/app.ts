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
  Pencil,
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
  Pencil,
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
  id: string;
  messages: {
    question: string;
    answer?: string;
    failed?: boolean;
  }[];
}

interface Employee {
  id: number;
  firstName: string;
  lastName: string;
  email: string;
  position: string | null;
  salary: number | null;
  leaveBalance: number | null;
  departmentId: number;
  departmentName: string;
}

interface Department {
  id: number;
  name: string;
  description: string | null;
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

  // Initialisation avec un identifiant unique
  active = signal<Thread>(this.createThread());

  draft = '';
  search = '';

  employees = signal<Employee[]>([]);
  departments = signal<Department[]>([]);
  status = signal('');

  private request = 0;
  private change = inject(ChangeDetectorRef);

  // Création d'une nouvelle conversation

  private createThread(): Thread {

    return {
      id: crypto.randomUUID(),
      messages: []
    };
  }

  // Navigation et chargement des données

  async open(index: number) {

    this.menu = false;
    this.page.set(index);
    this.search = '';

    const token = ++this.request;

    if (!index) return;

    this.status.set('Chargement…');

    try {

      const [departments, employees] = await Promise.all([
        this.list<Department>('departments'),
        index === 1 ? this.list<Employee>('employees') : Promise.resolve([])
      ]);
      if (token !== this.request) return;
      this.departments.set(departments);
      this.employees.set(employees);
      this.status.set('');

    } catch {

      if (token === this.request) {
        this.status.set(
            'Annuaire indisponible. Vérifiez le service RH sur le port 9090.'
        );
      }
    }
  }

  private async list<T>(resource: string): Promise<T[]> {
    const response = await fetch('/api/' + resource);
    if (!response.ok) throw Error();
    const data = await response.json();
    if (!Array.isArray(data)) throw Error();
    return data;
  }

  employee: Partial<Employee> = {};
  department: Partial<Department> = {};
  deleting = false;
  saving = signal(false);
  error = signal('');

  edit(dialog: HTMLDialogElement, item?: Employee | Department, deleting = false) {
    this.employee = item && 'firstName' in item ? { ...item } : {};
    this.department = item && 'name' in item ? { ...item } : {};
    this.deleting = deleting;
    this.error.set('');
    this.change.detectChanges();
    dialog.showModal();
  }

  async save(dialog: HTMLDialogElement) {
    if (this.saving()) return;
    const staff = this.page() === 1;
    const { id } = staff ? this.employee : this.department;
    const url = staff ? '/api/employees' : '/api/departments';
    const { firstName, lastName, email, position, salary, leaveBalance, departmentId } = this.employee;
    const { name, description } = this.department;
    const body = staff ? {
      firstName: firstName?.trim(), lastName: lastName?.trim(), email: email?.trim(),
      position: position?.trim() || null, salary: salary ?? null,
      leaveBalance: leaveBalance ?? null, departmentId
    } : { name: name?.trim(), description: description?.trim() || null };

    this.saving.set(true);
    this.error.set('');
    try {
      const response = await fetch(id == null ? url : url + '/' + id,
        this.deleting ? { method: 'DELETE' } : {
          method: id == null ? 'POST' : 'PUT',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify(body)
        });
      if (!response.ok) {
        let message = 'Opération impossible. Vérifiez les informations et réessayez.';
        if (response.status === 409) {
          message = this.deleting
            ? 'Réaffectez les collaborateurs de ce département avant de le supprimer.'
            : staff ? 'Cette adresse e-mail est déjà utilisée.' : 'Ce nom de département existe déjà.';
        } else if (response.status === 404) {
          message = 'Fiche ou département introuvable. Rechargez la liste.';
        }
        this.error.set(message);
        return;
      }
      dialog.close();
      await this.open(this.page());
    } catch {
      this.error.set('Service RH inaccessible. Vérifiez votre connexion.');
    } finally {
      this.saving.set(false);
    }
  }

  // Recherche

  matches(...values: (string | null)[]) {

    return values
        .join(' ')
        .toLowerCase()
        .includes(
            this.search.trim().toLowerCase()
        );
  }

  // Gestion des conversations

  select(thread?: Thread) {

    this.open(0);

    // Nouvelle discussion ou discussion existante
    const selectedThread = thread ?? this.createThread();

    this.active.set(selectedThread);

    this.draft = '';

    console.log(
        'Active conversation ID:',
        selectedThread.id
    );

    this.scroll();
  }

  // Suppression d'une conversation de l'historique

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

  get pending(): boolean {

    const last = this.active().messages.at(-1);

    return !!last && !last.answer && !last.failed;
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

    console.log(
        'Sending request - Conversation ID:',
        thread.id
    );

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

      if (
          typeof data.response !== 'string' ||
          !data.response.trim() ||
          !data.conversationId
      ) {
        throw Error('Invalid server response');
      }

      // Vérification de l'identifiant retourné

      if (data.conversationId !== thread.id) {

        throw Error(
            'Conversation ID mismatch'
        );
      }

      item.answer = data.response;

      console.log(
          'Response received - Conversation ID:',
          data.conversationId
      );

    } catch (error) {

      console.error('Chat request failed:', error);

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