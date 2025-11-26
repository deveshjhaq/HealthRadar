import React from 'react';
import { useNavigate } from 'react-router-dom';
import { Button } from '@/components/ui/button';
import { Stethoscope, ArrowLeft } from 'lucide-react';

const PrivacyPolicy = () => {
  const navigate = useNavigate();

  return (
    <div className="min-h-screen bg-gray-50">
      {/* Header */}
      <header className="bg-white border-b border-gray-200 sticky top-0 z-50 shadow-sm">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-4">
          <div className="flex items-center justify-between">
            <div className="flex items-center space-x-2 cursor-pointer" onClick={() => navigate('/')}>
              <div className="w-10 h-10 bg-gradient-to-br from-blue-500 to-blue-600 rounded-lg flex items-center justify-center">
                <Stethoscope className="w-6 h-6 text-white" />
              </div>
              <span className="text-2xl font-bold text-gray-900">HealthRadar</span>
            </div>
            <Button variant="outline" onClick={() => navigate('/')}>
              <ArrowLeft className="w-4 h-4 mr-2" />
              Back to Home
            </Button>
          </div>
        </div>
      </header>

      {/* Content */}
      <div className="max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-12">
        <h1 className="text-4xl font-bold text-gray-900 mb-8">Privacy Policy</h1>

        <div className="bg-white rounded-lg shadow-sm p-8 space-y-6 text-gray-700">
          <p>
            HealthRadar Technologies Private Limited ("us", "we", or "HealthRadar", which also includes its affiliates) is the author and publisher of the internet resource www.healthradar.com ("Website") on the world wide web as well as the software, services and applications provided by HealthRadar, including but not limited to the mobile application 'HealthRadar' (together with the Website, referred to as the "Services").
          </p>

          <p>
            This privacy policy ("Privacy Policy") explains how we collect, use, share, disclose and protect Personal information about the Users of the Services, including the Practitioners (as defined in the Terms of Use), the End-Users (as defined in the Terms of Use), and the visitors of Website (jointly and severally referred to as "you" or "Users" in this Privacy Policy). We created this Privacy Policy to demonstrate our commitment to the protection of your privacy and your personal information. Your use of and access to the Services is subject to this Privacy Policy and our Terms of Use.
          </p>

          <p className="font-semibold text-gray-900">
            BY USING THE SERVICES OR BY OTHERWISE GIVING US YOUR INFORMATION, YOU WILL BE DEEMED TO HAVE READ, UNDERSTOOD AND AGREED TO THE PRACTICES AND POLICIES OUTLINED IN THIS PRIVACY POLICY AND AGREE TO BE BOUND BY THE PRIVACY POLICY. YOU HEREBY CONSENT TO OUR COLLECTION, USE AND SHARING, DISCLOSURE OF YOUR INFORMATION AS DESCRIBED IN THIS PRIVACY POLICY.
          </p>

          <h2 className="text-2xl font-bold text-gray-900 mt-8">1. WHY THIS PRIVACY POLICY?</h2>
          <p>
            This Privacy Policy is published in compliance with, inter alia:
          </p>
          <ul className="list-disc list-inside space-y-2 ml-4">
            <li>Section 43A of the Information Technology Act, 2000;</li>
            <li>Regulation 4 of the Information Technology (Reasonable Security Practices and Procedures and Sensitive Personal Information) Rules, 2011 (the "SPI Rules");</li>
            <li>Regulation 3(1) of the Information Technology (Intermediaries Guidelines) Rules, 2011.</li>
          </ul>

          <h2 className="text-2xl font-bold text-gray-900 mt-8">2. COLLECTION OF PERSONAL INFORMATION</h2>
          <p>
            When you access the Services, or through any interaction with us via emails, telephone calls or other correspondence, we may ask you to voluntarily provide us with certain information that personally identifies you or could be used to personally identify you. Information collected by us from you may include (but is not limited to):
          </p>
          <ul className="list-disc list-inside space-y-2 ml-4">
            <li>Contact data (such as your email address and phone number);</li>
            <li>Demographic data (such as your gender, your date of birth and your pin code);</li>
            <li>Data regarding your usage of the services and history of appointments;</li>
            <li>Insurance data (such as your insurance carrier and insurance plan);</li>
            <li>Other information that you voluntarily choose to provide to us;</li>
            <li>Data shared by the Practitioners pertaining to the treatment availed by you.</li>
          </ul>

          <h2 className="text-2xl font-bold text-gray-900 mt-8">3. INFORMATION SECURITY</h2>
          <p>
            HealthRadar implements reasonable security practices and procedures and has a comprehensive documented information security programme and information security policies that contain managerial, technical, operational and physical security control measures that are commensurate with respect to the information being collected and the nature of HealthRadar's business.
          </p>
          <p>
            HealthRadar takes your right to privacy very seriously and other than as specifically stated in this Privacy Policy, will only disclose your Personal Information in the event it is required to do so by law, rule, regulation, law enforcement agency, governmental official, legal authority or similar requirements.
          </p>

          <h2 className="text-2xl font-bold text-gray-900 mt-8">4. USE OF INFORMATION</h2>
          <p>
            HealthRadar may use certain information of yours for the following purposes:
          </p>
          <ul className="list-disc list-inside space-y-2 ml-4">
            <li>For the purpose of providing you the Services;</li>
            <li>For commercial purposes and in an aggregated or non-personally identifiable form for research, statistical analysis and business intelligence purposes;</li>
            <li>For communication purpose so as to provide you a better way of booking appointments and for obtaining feedback;</li>
            <li>For debugging customer support related issues;</li>
            <li>Processing payment instructions including those through independent third party service providers.</li>
          </ul>

          <h2 className="text-2xl font-bold text-gray-900 mt-8">5. COOKIES</h2>
          <p>
            The Website uses temporary cookies to store certain data that is used by HealthRadar and its service providers for the technical administration of the Website, research and development, and for User administration. You may adjust your internet browser to disable cookies. If cookies are disabled you may still use the Website, but the Website may be limited in the use of some of the features.
          </p>

          <h2 className="text-2xl font-bold text-gray-900 mt-8">6. CONFIDENTIALITY AND SECURITY</h2>
          <p>
            Your Personal Information is maintained by HealthRadar in electronic form. HealthRadar takes all necessary precautions to protect your personal information both online and off-line, and implements reasonable security practices and measures including certain managerial, technical, operational and physical security control measures.
          </p>
          <p>
            No administrator at HealthRadar will have knowledge of your password. It is important for you to protect against unauthorized access to your password, your computer and your mobile phone. Be sure to log off from the Website when finished.
          </p>

          <h2 className="text-2xl font-bold text-gray-900 mt-8">7. CHANGE TO PRIVACY POLICY</h2>
          <p>
            HealthRadar may update this Privacy Policy at any time, with or without advance notice. In the event there are significant changes in the way HealthRadar treats User's personally identifiable information, or in the Privacy Policy itself, HealthRadar will display a notice on the Website or send Users an email.
          </p>

          <h2 className="text-2xl font-bold text-gray-900 mt-8">8. CHILDREN'S AND MINOR'S PRIVACY</h2>
          <p>
            HealthRadar strongly encourages parents and guardians to supervise the online activities of their minor children and consider using parental control tools available from online services and software manufacturers. Although the HealthRadar Website and Services are not intended for use by minors, HealthRadar respects the privacy of minors who may inadvertently use the internet or the mobile application.
          </p>

          <h2 className="text-2xl font-bold text-gray-900 mt-8">9. CONSENT TO THIS POLICY</h2>
          <p>
            You acknowledge that this Privacy Policy is a part of the Terms of Use of the Website and the other Services, and you unconditionally agree that becoming a User of the Website and its Services signifies your assent to this Privacy Policy, and consent to HealthRadar using, collecting, processing and/or disclosing your Personal Information in the manner and for the purposes set out in this Privacy Policy.
          </p>

          <h2 className="text-2xl font-bold text-gray-900 mt-8">10. CONTACT US</h2>
          <p>
            Should you have questions about this Privacy Policy or HealthRadar's information collection, use and disclosure practices, you may contact the Data Protection Officer:
          </p>
          <div className="bg-gray-50 p-6 rounded-lg mt-4">
            <p className="font-semibold text-gray-900">Data Protection Officer</p>
            <p>HealthRadar Technologies Pvt Ltd</p>
            <p>123 Healthcare Avenue</p>
            <p>Medical District</p>
            <p>Bangalore - 560001</p>
            <p className="mt-2">Email: <a href="mailto:privacy@healthradar.com" className="text-blue-600 hover:underline">privacy@healthradar.com</a></p>
            <p>Support: <a href="mailto:support@healthradar.com" className="text-blue-600 hover:underline">support@healthradar.com</a></p>
          </div>

          <div className="border-t border-gray-200 mt-8 pt-8">
            <p className="text-sm text-gray-600">
              Last updated: November 2025
            </p>
            <p className="text-sm text-gray-600 mt-2">
              © 2025 HealthRadar. All rights reserved.
            </p>
          </div>
        </div>
      </div>
    </div>
  );
};

export default PrivacyPolicy;
