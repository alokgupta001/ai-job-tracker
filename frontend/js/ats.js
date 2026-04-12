// ATS Tool — File upload + paste support
(function () {
    let uploadedResumeText = '';

    document.addEventListener('DOMContentLoaded', () => {
        // ═══ TAB SWITCHING ═══
        const tabs = document.querySelectorAll('.resume-tab');
        const pastePanel = document.getElementById('paste-panel');
        const uploadPanel = document.getElementById('upload-panel');

        tabs.forEach(tab => {
            tab.addEventListener('click', () => {
                tabs.forEach(t => t.classList.remove('active'));
                tab.classList.add('active');
                if (tab.dataset.tab === 'paste') {
                    pastePanel.style.display = '';
                    uploadPanel.style.display = 'none';
                } else {
                    pastePanel.style.display = 'none';
                    uploadPanel.style.display = '';
                }
            });
        });

        // ═══ ACTIVE TAB STYLING ═══
        const style = document.createElement('style');
        style.textContent = `.resume-tab.active { background: rgba(240,185,11,0.1) !important; color: var(--accent-gold) !important; border-color: var(--border-glow) !important; }`;
        document.head.appendChild(style);

        // ═══ DROP ZONE ═══
        const dropZone = document.getElementById('ats-drop-zone');
        const fileInput = document.getElementById('ats-resume-file');
        const fileInfo = document.getElementById('ats-file-info');
        const fileName = document.getElementById('ats-file-name');
        const fileClear = document.getElementById('ats-file-clear');

        dropZone.addEventListener('click', () => fileInput.click());
        dropZone.addEventListener('dragover', (e) => {
            e.preventDefault();
            dropZone.style.borderColor = 'var(--accent-gold)';
            dropZone.style.background = 'rgba(240,185,11,0.06)';
        });
        dropZone.addEventListener('dragleave', () => {
            dropZone.style.borderColor = '';
            dropZone.style.background = '';
        });
        dropZone.addEventListener('drop', (e) => {
            e.preventDefault();
            dropZone.style.borderColor = '';
            dropZone.style.background = '';
            if (e.dataTransfer.files.length) handleFile(e.dataTransfer.files[0]);
        });

        fileInput.addEventListener('change', () => {
            if (fileInput.files.length) handleFile(fileInput.files[0]);
        });

        fileClear.addEventListener('click', () => {
            uploadedResumeText = '';
            fileInput.value = '';
            fileInfo.style.display = 'none';
            dropZone.style.display = '';
        });

        function handleFile(file) {
            const ext = file.name.split('.').pop().toLowerCase();
            fileName.textContent = `📄 ${file.name}`;
            fileInfo.style.display = 'flex';
            fileInfo.style.alignItems = 'center';
            dropZone.style.display = 'none';

            if (ext === 'txt') {
                const reader = new FileReader();
                reader.onload = (e) => { uploadedResumeText = e.target.result; };
                reader.readAsText(file);
            } else if (ext === 'pdf') {
                // Use PDF.js from CDN to extract text
                extractPdfText(file);
            } else if (ext === 'docx' || ext === 'doc') {
                // Read raw text from docx XML
                extractDocxText(file);
            } else {
                window.ui.showToast('Unsupported file type. Use PDF, DOCX, or TXT.', 'error');
                fileInfo.style.display = 'none';
                dropZone.style.display = '';
            }
        }

        async function extractPdfText(file) {
            // Load PDF.js dynamically if not already loaded
            if (!window.pdfjsLib) {
                const script = document.createElement('script');
                script.src = 'https://cdnjs.cloudflare.com/ajax/libs/pdf.js/3.11.174/pdf.min.js';
                await new Promise((resolve, reject) => {
                    script.onload = resolve;
                    script.onerror = reject;
                    document.head.appendChild(script);
                });
                window.pdfjsLib.GlobalWorkerOptions.workerSrc = 'https://cdnjs.cloudflare.com/ajax/libs/pdf.js/3.11.174/pdf.worker.min.js';
            }

            try {
                const arrayBuffer = await file.arrayBuffer();
                const pdf = await window.pdfjsLib.getDocument({ data: arrayBuffer }).promise;
                let fullText = '';
                for (let i = 1; i <= pdf.numPages; i++) {
                    const page = await pdf.getPage(i);
                    const content = await page.getTextContent();
                    fullText += content.items.map(item => item.str).join(' ') + '\n';
                }
                uploadedResumeText = fullText.trim();
                window.ui.showToast(`Extracted ${uploadedResumeText.split(/\s+/).length} words from PDF`, 'success');
            } catch (err) {
                console.error('PDF extraction error:', err);
                window.ui.showToast('Could not read PDF. Try pasting the text instead.', 'error');
                fileInfo.style.display = 'none';
                dropZone.style.display = '';
            }
        }

        async function extractDocxText(file) {
            try {
                const arrayBuffer = await file.arrayBuffer();
                // DOCX files are ZIP archives — extract word/document.xml and strip XML tags
                // Use JSZip from CDN
                if (!window.JSZip) {
                    const script = document.createElement('script');
                    script.src = 'https://cdnjs.cloudflare.com/ajax/libs/jszip/3.10.1/jszip.min.js';
                    await new Promise((resolve, reject) => {
                        script.onload = resolve;
                        script.onerror = reject;
                        document.head.appendChild(script);
                    });
                }
                const zip = await window.JSZip.loadAsync(arrayBuffer);
                const docXml = await zip.file('word/document.xml').async('text');
                // Strip XML tags and extract text
                const text = docXml.replace(/<[^>]+>/g, ' ').replace(/\s+/g, ' ').trim();
                uploadedResumeText = text;
                window.ui.showToast(`Extracted ${text.split(/\s+/).length} words from DOCX`, 'success');
            } catch (err) {
                console.error('DOCX extraction error:', err);
                window.ui.showToast('Could not read DOCX. Try pasting the text instead.', 'error');
                fileInfo.style.display = 'none';
                dropZone.style.display = '';
            }
        }

        // ═══ FORM SUBMISSION ═══
        document.getElementById('ats-form')?.addEventListener('submit', async (e) => {
            e.preventDefault();
            const btn = e.target.querySelector('button[type=submit]');
            btn.innerHTML = '⏳ Analyzing...'; btn.disabled = true;

            // Determine which resume source to use
            const pasteTab = document.querySelector('.resume-tab[data-tab="paste"]');
            const isPasteActive = pasteTab.classList.contains('active');
            let resumeText = '';

            if (isPasteActive) {
                resumeText = document.getElementById('resumeText').value.trim();
            } else {
                resumeText = uploadedResumeText.trim();
            }

            if (!resumeText) {
                window.ui.showToast('Please provide your resume text or upload a file', 'error');
                btn.innerHTML = '🔍 Analyze with AI'; btn.disabled = false;
                return;
            }

            try {
                const res = await window.apiFetch('/api/ats/analyze', {
                    method: 'POST',
                    body: JSON.stringify({
                        jobTitle: document.getElementById('jobTitle').value,
                        jobDescription: document.getElementById('jobDescription').value,
                        resumeText: resumeText
                    })
                });
                if (res && res.ok) renderResults(res.data);
                else window.ui.showToast('Analysis failed', 'error');
            } catch (err) { window.ui.showToast('Server error', 'error'); }
            finally { btn.innerHTML = '🔍 Analyze with AI'; btn.disabled = false; }
        });
    });

    function renderResults(data) {
        document.getElementById('ats-results').style.display = 'block';

        // Verdict
        const vb = document.getElementById('verdict-box');
        let vc = 'borderline', vt = '⚠️ BORDERLINE';
        if (data.verdict === 'LIKELY_TO_PASS') { vc = 'pass'; vt = '✅ LIKELY TO PASS'; }
        if (data.verdict === 'LIKELY_TO_FAIL') { vc = 'fail'; vt = '❌ LIKELY TO FAIL'; }
        vb.innerHTML = `<div class="verdict ${vc}">${vt}</div>`;

        // Score
        const score = data.atsScore || 0;
        document.getElementById('score-val').innerHTML = `${score}<span class="score-suffix">%</span>`;
        document.getElementById('score-ring').style.background = `conic-gradient(${score >= 70 ? 'var(--accent-emerald)' : score >= 40 ? 'var(--accent-amber)' : 'var(--accent-rose)'} ${score}%, rgba(255,255,255,0.05) 0%)`;

        // Keywords
        const kb = document.getElementById('keywords-box');
        kb.innerHTML = '';
        if (data.keywordDensity) {
            data.keywordDensity.forEach(k => {
                kb.innerHTML += `<span class="keyword-pill ${k.found ? 'found' : 'missing'}">${k.found ? '✓' : '✗'} ${k.keyword}</span>`;
            });
        }
        if (data.missingKeywords?.length) {
            data.missingKeywords.forEach(k => {
                if (!kb.innerHTML.includes(k)) kb.innerHTML += `<span class="keyword-pill missing">✗ ${k}</span>`;
            });
        }

        // Checks
        const cb = document.getElementById('checks-box');
        cb.innerHTML = '';
        if (data.formattingChecks) {
            data.formattingChecks.forEach(fc => {
                cb.innerHTML += `
                    <div class="check-item ${fc.passed ? 'passed' : 'failed'}">
                        <div class="check-icon">${fc.passed ? '✅' : '❌'}</div>
                        <div>
                            <div class="check-title">${fc.rule}</div>
                            <div class="check-desc">${fc.suggestion}</div>
                        </div>
                    </div>`;
            });
        }

        document.getElementById('ats-results').scrollIntoView({ behavior: 'smooth', block: 'start' });
    }
})();
