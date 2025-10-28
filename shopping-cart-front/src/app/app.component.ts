import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet],
  template: `
    <div class="container">
      <header class="text-center mb-3">
        <h1>Shopping Cart with Sales Tax</h1>
        <p>Add items to your cart and see real-time tax calculations</p>
        <p>Tax Rate: 8.5%</p>
      </header>
      
      <main>
        <router-outlet></router-outlet>
      </main>
      
      <footer class="text-center mt-3">
        <small>This is a simple shopping cart application with sales tax calculation. Written to test my skills with Angular and Spring Boot. 
        <br> Backend: Spring Boot | Frontend: Angular
        <br> Written by <a href="https://www.linkedin.com/in/majid-vakili/">Majid Vakili</a>
        </small>
        

      </footer>
    </div>
  `,
  styles: [`
    header {
      border-bottom: 1px solid #ccc;
      padding-bottom: 10px;
      margin-bottom: 20px;
    }
    
    footer {
      border-top: 1px solid #ccc;
      padding-top: 10px;
      margin-top: 20px;
    }
  `]
})
export class AppComponent {
  title = 'shopping-cart-frontend';
}