import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class ExampleService {

  constructor() { }

  getWelcomeMessage(): string {
    return 'This is a basic template using Angular 17 and PrimeNG. Ready to start working!';
  }
}