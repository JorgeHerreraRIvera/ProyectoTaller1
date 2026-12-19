import {
  Component,
  OnInit,
  OnDestroy,
  ElementRef,
  ViewChild,
  inject
} from '@angular/core';

import { CommonModule } from '@angular/common';

import {
  ActivatedRoute,
  Router
} from '@angular/router';

import {
  DomSanitizer,
  SafeResourceUrl
} from '@angular/platform-browser';

import { Subscription } from 'rxjs';

import { renderAsync } from 'docx-preview';

import {
  DigitalService
} from '../../core/services/digital';

@Component({
  selector: 'app-visor-digital',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './visor-digital.html',
  styleUrl: './visor-digital.css'
})
export class VisorDigital
  implements OnInit, OnDestroy {

  private digitalService =
    inject(DigitalService);

  private route = inject(ActivatedRoute);

  private router = inject(Router);

  private sanitizer = inject(DomSanitizer);

  @ViewChild('contenedorDocx', { static: true })
  contenedorDocx!: ElementRef<HTMLDivElement>;

  codt = 0;

  codtipo = 0;

  formato = '';

  contenidoTexto = '';

  urlPdf: SafeResourceUrl | null = null;

  cargando = false;

  mensajeError = '';

  private urlTemporal: string | null = null;

  private consulta?: Subscription;

  private destruido = false;

  // ==========================================
  // INICIALIZACION
  // ==========================================

  ngOnInit(): void {

    this.codt = Number(
      this.route.snapshot.paramMap.get('codt')
    );

    this.codtipo = Number(
      this.route.snapshot.paramMap.get('codtipo')
    );

    this.cargarDocumento();
  }

  // ==========================================
  // RECUPERAR DOCUMENTO
  // ==========================================

  cargarDocumento(): void {

    this.consulta?.unsubscribe();

    this.cargando = true;

    this.mensajeError = '';

    this.consulta =
      this.digitalService
        .obtenerDocumento(

          this.codt,

          this.codtipo

        ).subscribe({

          next: archivo => {

            void this.mostrarDocumento(archivo);

          },

          error: async error => {

            const mensaje =
              await this.obtenerMensajeError(error);

            if (this.destruido) {
              return;
            }

            this.cargando = false;

            this.mensajeError = mensaje;

          }

        });
  }

  // ==========================================
  // IDENTIFICAR Y VISUALIZAR FORMATO
  // ==========================================

  private async mostrarDocumento(
    archivo: Blob
  ): Promise<void> {

    try {

      const tipo =
        archivo.type.toLowerCase();

      // DOCUMENTO PDF

      if (tipo.includes('application/pdf')) {

        this.formato = 'PDF';

        this.urlTemporal =
          URL.createObjectURL(archivo);

        this.urlPdf =
          this.sanitizer
            .bypassSecurityTrustResourceUrl(

              this.urlTemporal

            );

      // DOCUMENTO TXT

      } else if (tipo.includes('text/plain')) {

        this.formato = 'TXT';

        const contenido = await archivo.text();

        if (!this.destruido) {

          this.contenidoTexto = contenido;

        }

      // DOCUMENTO DOCX

      } else if (

        tipo.includes(

          'wordprocessingml.document'

        )

      ) {

        this.formato = 'DOCX';

        await renderAsync(

          archivo,

          this.contenedorDocx.nativeElement,

          undefined,

          {

            className: 'docx',

            inWrapper: true,

            breakPages: true,

            ignoreWidth: false,

            ignoreHeight: false,

            renderAltChunks: false

          }

        );

      } else {

        this.mensajeError =
          'Formato de documento no compatible.';

      }

    } catch {

      this.mensajeError =
        'No se pudo visualizar el documento.';

    } finally {

      this.cargando = false;

    }

  }

  // ==========================================
  // VOLVER A LA BUSQUEDA
  // ==========================================

  volver(): void {

    this.router.navigate(['/']);
  }

  // ==========================================
  // LIBERAR RECURSOS
  // ==========================================

  ngOnDestroy(): void {

    this.destruido = true;

    this.consulta?.unsubscribe();

    if (this.urlTemporal) {

      URL.revokeObjectURL(

        this.urlTemporal

      );

      this.urlTemporal = null;

    }

  }

  private async obtenerMensajeError(
    error: any
  ): Promise<string> {

    let respuesta = error?.error;

    // Convertir el Blob de error a JSON

    if (respuesta instanceof Blob) {

      try {

        const contenido = await respuesta.text();

        respuesta = JSON.parse(contenido);

      } catch {

        respuesta = null;

      }
    }

    // Priorizar el mensaje del backend

    if (
      typeof respuesta?.mensaje === 'string' &&
      respuesta.mensaje.trim() !== ''
    ) {

      return respuesta.mensaje;

    }

    // Errores técnicos de conexión

    if (error?.status === 0) {

      return 'No se pudo establecer conexión con el servidor.';

    }

    if (
      error?.status === 401 ||
      error?.status === 403
    ) {

      return 'No tiene autorización para visualizar este documento.';

    }

    return 'No se pudo recuperar el documento.';
  }

}