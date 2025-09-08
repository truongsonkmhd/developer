import { Directive, ElementRef, HostListener } from "@angular/core";

@Directive({
    selector: '[appNoNumber]'
})
export class NoNumberDirective{
    constructor(
        private el: ElementRef<HTMLInputElement>
    ){}

    @HostListener('keydown',['$event'])
    onKeydown(e: KeyboardEvent){
        const k = e.key;

        const allow = [
            'Backspace','Delete','Tab','Escape','Enter','ArrowLeft','ArrowRight','Home','End'
        ];

        if(allow.includes(k) || e.ctrlKey || e.metaKey) return;
        if(k >= '0' && k<='9') e.preventDefault();
    }

    @HostListener('paste',['$event'])
    onPaste(e: ClipboardEvent){
        const text = e.clipboardData?.getData('text') ?? '';
        if(/\d/.test(text)) e.preventDefault();
    }

    @HostListener('input')
    onInput(){
        const cleaned = this.el.nativeElement.value.replace(/\d+/g,'');
        if(cleaned !== this.el.nativeElement.value){
            this.el.nativeElement.value = cleaned;
            this.el.nativeElement.dispatchEvent(new Event('input'))
        }
    }
}