import { Component, OnInit, ViewChild } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatIconModule } from '@angular/material/icon';
import { CommonModule, NgIf } from '@angular/common';
import { TranslocoModule, TranslocoService } from '@ngneat/transloco';
import { BYTService } from 'app/services/byt.service';
import { RoleUser } from 'app/models/User.Model';
import { FuseAlertComponent, FuseAlertType } from '@fuse/components/alert';
import { FormsModule, NgForm, ReactiveFormsModule, UntypedFormBuilder, UntypedFormGroup, Validators } from '@angular/forms';
import { AuthService } from 'app/core/auth/auth.service';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatCheckboxModule } from '@angular/material/checkbox';

@Component({
    selector: 'auth-sso-callback',
    templateUrl: './sso-callback.component.html',
    standalone: true,
    imports: [
        RouterLink,
        FuseAlertComponent,
        NgIf,
        FormsModule,
        ReactiveFormsModule,
        MatFormFieldModule,
        MatInputModule,
        MatButtonModule,
        MatIconModule,
        MatCheckboxModule,
        MatProgressSpinnerModule,
        TranslocoModule,
    ]
})
export class SsoCallbackComponent implements OnInit {
    @ViewChild('signInNgForm') signInNgForm: NgForm;
    roleUser = RoleUser;
    alert: { type: FuseAlertType; message: string } = {
        type: 'success',
        message: '',
    };
    signInForm: UntypedFormGroup;
    showAlert: boolean = false;
    isLoading = true;
    error: string | null = null;

    constructor(
        private route: ActivatedRoute,
        private router: Router,
        private bytService: BYTService,
        private _authService: AuthService,
        private _formBuilder: UntypedFormBuilder,
        private _router: Router,
        private _transloco: TranslocoService,
        private _activatedRoute: ActivatedRoute,
    ) { }

    ngOnInit(): void {

        this.signInForm = this._formBuilder.group({
            username: ['', [Validators.required]],
            password: ['', Validators.required],
            isRememberMe: [false],
        });

        this.route.queryParams.subscribe(params => {
            const code = params['code'];
            const state = params['state'];

            if (!code) {
                this.handleError('Không nhận được mã xác thực từ VieID');
                return;
            }

            this._authService.signInWithEid(code).subscribe({
                next: (value) => {
                    let redirectURL =
                        this._activatedRoute.snapshot.queryParamMap.get(
                            'redirectURL'
                        ) || '/signed-in-redirect';
                    let isCheckBCA = false;
                    if (value.status && value.statusCode == 200 && value.data.user) {
                        redirectURL = '/home';
                    }
                    // Navigate to the redirect url
                    console.log("redirectURL", redirectURL)
                    this._router.navigateByUrl(redirectURL);
                },
                error: (err) => {
                    this.handleError('Xác thực thất bại. Vui lòng thử lại.');
                    console.error('SSO Error:', err);
                }
            });
        });
    }

    private handleError(message: string): void {
        this.isLoading = false;
        this.error = message;
    }
}