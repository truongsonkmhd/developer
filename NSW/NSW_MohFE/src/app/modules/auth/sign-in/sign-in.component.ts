import { NgIf } from '@angular/common';
import { Component, OnInit, ViewChild, ViewEncapsulation } from '@angular/core';
import {
    FormsModule,
    NgForm,
    ReactiveFormsModule,
    UntypedFormBuilder,
    UntypedFormGroup,
    Validators,
} from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { fuseAnimations } from '@fuse/animations';
import { FuseAlertComponent, FuseAlertType } from '@fuse/components/alert';
import { TranslocoModule, TranslocoService } from '@ngneat/transloco';
import { AuthService } from 'app/core/auth/auth.service';
import { RoleUser } from 'app/models/User.Model';
import { BYTService } from '../../../services/byt.service';

@Component({
    selector: 'auth-sign-in',
    templateUrl: './sign-in.component.html',
    encapsulation: ViewEncapsulation.None,
    animations: fuseAnimations,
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
    ],
})
export class AuthSignInComponent implements OnInit {
    @ViewChild('signInNgForm') signInNgForm: NgForm;
    roleUser = RoleUser;
    alert: { type: FuseAlertType; message: string } = {
        type: 'success',
        message: '',
    };
    signInForm: UntypedFormGroup;
    showAlert: boolean = false;

    /**
     * Constructor
     */
    constructor(
        private _activatedRoute: ActivatedRoute,
        private _authService: AuthService,
        private _formBuilder: UntypedFormBuilder,
        private _router: Router,
        private _transloco: TranslocoService,
        private bytService: BYTService
    ) { }

    // -----------------------------------------------------------------------------------------------------
    // @ Lifecycle hooks
    // -----------------------------------------------------------------------------------------------------

    /**
     * On init
     */
    ngOnInit(): void {
        // Create the form
        this.signInForm = this._formBuilder.group({
            username: ['shinn', [Validators.required]],
            password: ['shinn', Validators.required],
            isRememberMe: [false],
        });
    }

    // -----------------------------------------------------------------------------------------------------
    // @ Public methods
    // -----------------------------------------------------------------------------------------------------

    /**
     * Sign in
     */
    signIn(): void {
        // Return if the form is invalid
        if (this.signInForm.invalid) {
            return;
        }

        // Disable the form
        this.signInForm.disable();

        // Hide the alert
        this.showAlert = false;
        // Sign in

        this._authService.signIn(this.signInForm.value).subscribe({
            next: (value) => {
                // Set the redirect url.
                // The '/signed-in-redirect' is a dummy url to catch the request and redirect the user
                // to the correct page after a successful sign in. This way, that url can be set via
                // routing file and we don't have to touch here.
                let redirectURL =
                    this._activatedRoute.snapshot.queryParamMap.get(
                        'redirectURL'
                    ) || '/signed-in-redirect';
                let isCheckBCA = false;
                if (value.data.user && value.data.user.roles) {
                    value.data.user.roles.forEach((element) => {
                        if (element == this.roleUser.SHARE_DATA) {
                            redirectURL = '/ho-so/chia-se';
                        }
                    });
                }
                // Navigate to the redirect url
                this._router.navigateByUrl(redirectURL);
            },
            error: (response) => {
                // const redirectURL =
                //     this._activatedRoute.snapshot.queryParamMap.get(
                //         'redirectURL'
                //     ) || '/signed-in-redirect';
                // console.log('redirectURL: ', redirectURL);
                // // Navigate to the redirect url
                // this._router.navigateByUrl(redirectURL);

                // Re-enable the form
                this.signInForm.enable();
                if (response.status == 401) {
                    this.alert = {
                        type: 'error',
                        message: this._transloco.translate(
                            'invalidThongTinDangNhap'
                        ),
                    };
                } else {
                    // Set the alert
                    this.alert = {
                        type: 'error',
                        message: response.error.detail,
                    };
                }
                if (!response.error.detail) {
                    this.alert = {
                        type: 'error',
                        message: this._transloco.translate('errorSignIn'),
                    };
                }
                // Reset the form
                // this.signInNgForm.resetForm();
                // message: this._transloco.translate(
                //     'invalidThongTinDangNhap'
                // ),

                // Show the alert
                this.showAlert = true;
            },
        });
    }

    signInWithHNUEID() { }

    loginWithBYTSSO(): void {
        try {
            this.bytService.initiateSSO();
        } catch (error) {
            console.error('Error initiating SSO:', error);
        }
    }

}
